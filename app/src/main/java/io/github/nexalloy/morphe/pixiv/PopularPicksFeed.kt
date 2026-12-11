package io.github.nexalloy.morphe.pixiv

import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import java.io.IOException
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.UUID
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException

internal typealias PicksFetch = (String, PopularPicksFeed.Cancellation) -> JsonObject

internal class PopularPicksFeed(
    private val executor: Executor = Executors.newSingleThreadExecutor { task ->
        Thread(task, "Pixiv popular picks").apply { isDaemon = true }
    },
    private val now: () -> Long = { System.nanoTime() / 1_000_000 },
) {
    internal class HttpStatusException(
        val code: Int,
        val body: String,
        val rawResponse: Any? = null,
    ) : IOException("Pixiv search failed with HTTP $code")

    private val sessions = LinkedHashMap<String, Session>(4, 0.75f, true)

    fun matches(url: String): Boolean = route(url) != null

    fun load(
        url: String, owner: String, minimum: Int,
        fetch: PicksFetch, prefetch: PicksFetch, cancelled: () -> Boolean,
    ): JsonObject {
        if (cancelled()) throw IOException("Canceled")
        val route = route(url) ?: throw IOException("Unsupported popular picks search")
        val index = if (route.query.containsKey("nexalloy_picks")) {
            route.query["nexalloy_page"]?.toIntOrNull()?.takeIf { it >= 0 }
                ?: throw IOException("Invalid popular picks page. Refresh the search.")
        } else 0
        val session = synchronized(sessions) {
            val expired = sessions.values.filter { now() - it.accessed >= CACHE_LIFETIME }
            expired.forEach { sessions.remove(it.id); it.cancel() }
            val id = route.query["nexalloy_picks"]
            val session = if (id != null) {
                sessions[id]?.takeIf { it.owner == owner && it.minimum == minimum && it.route.path == route.path }
                    ?: throw IOException("Popular picks expired. Refresh the search.")
            } else {
                sessions.values.firstOrNull {
                    it.owner == owner && it.minimum == minimum && it.route == route && it.hasFirstPage()
                } ?: Session(UUID.randomUUID().toString(), owner, minimum, route).also { sessions[it.id] = it }
            }
            while (sessions.size > MAX_SEARCHES) {
                val oldest = sessions.keys.first()
                sessions.remove(oldest)?.cancel()
            }
            session.accessed = now()
            session
        }
        val (job, created) = session.job(index, fetch)
        if (created) job.task.run()
        val result = try {
            await(job, cancelled)
        } catch (error: Exception) {
            if (error is ExecutionException || error is CancellationException) session.remove(index, job)
            when (error) {
                is ExecutionException -> throw error.cause ?: error
                is InterruptedException -> {
                    job.cancel()
                    Thread.currentThread().interrupt()
                    throw IOException("Canceled", error)
                }
                is CancellationException -> throw IOException("Canceled", error)
                else -> throw error
            }
        }
        if (!result["next_url"].isJsonNull) {
            val (next, new) = session.job(index + 1, prefetch)
            if (new) executor.execute(next.task)
        }
        return result.deepCopy()
    }

    private fun await(job: Job, cancelled: () -> Boolean): JsonObject {
        while (true) {
            if (cancelled() || Thread.currentThread().isInterrupted) {
                job.cancel()
                throw IOException("Canceled")
            }
            try {
                return job.task.get(100, TimeUnit.MILLISECONDS)
            } catch (_: TimeoutException) {
                continue
            }
        }
    }

    internal class Cancellation {
        @Volatile private var stopped = false
        private var cancelCall: (() -> Unit)? = null

        fun check() { if (stopped || Thread.currentThread().isInterrupted) throw IOException("Canceled") }
        @Synchronized fun attach(action: (() -> Unit)?) {
            cancelCall = action
            if (stopped) action?.invoke()
        }
        @Synchronized fun cancel() { stopped = true; cancelCall?.invoke() }
    }

    private class Job(block: (Cancellation) -> JsonObject) {
        val cancellation = Cancellation()
        val task = FutureTask { try { block(cancellation) } finally { cancellation.attach(null) } }
        // A waiter can cancel after compute commits a page but before FutureTask publishes it.
        fun cancel() { cancellation.cancel() }
    }

    private inner class Session(val id: String, val owner: String, val minimum: Int, val route: Route) {
        var accessed = now()
        private val pages = LinkedHashMap<Int, Job>()
        @Volatile private var nextIndex = 0
        private val effectiveMinimum = maxOf(minimum, route.queryBookmarkMin ?: 0)
        private val effectiveMaximum = route.queryBookmarkMax
        private val allowedTypes = route.allowedTypes()
        private var state = State(
            previewDone = false,
            next = route.tagUrl(effectiveMinimum) ?: route.fallbackUrl(),
            fallbackQueued = route.tagUrl(effectiveMinimum) != null,
            buffer = emptyList(),
            seen = emptySet(),
            visited = emptySet(),
        )

        fun hasFirstPage() = synchronized(pages) { nextIndex == 0 || pages.containsKey(0) }
        fun cancel() = synchronized(pages) { pages.values.forEach(Job::cancel) }
        fun remove(index: Int, job: Job) = synchronized(pages) { if (pages[index] === job) pages.remove(index) }

        fun job(index: Int, fetch: PicksFetch): Pair<Job, Boolean> = synchronized(pages) {
            pages[index]?.let { return it to false }
            if (index != nextIndex || index !in 0 until MAX_PAGES) throw IOException("Popular picks page expired. Refresh the search.")
            val job = Job { cancellation -> compute(index, fetch, cancellation) }
            pages[index] = job
            while (pages.size > CACHED_PAGES) pages.remove(pages.keys.first())
            job to true
        }

        private fun matchesFilters(item: JsonObject): Boolean {
            if (allowedTypes != null) {
                val type = item["type"]?.takeIf { it.isJsonPrimitive }?.asString
                if (type != null && type !in allowedTypes) return false
            }
            val count = item["total_bookmarks"]?.takeIf { it.isJsonPrimitive }?.asString?.toIntOrNull()
                ?: return false
            if (count < effectiveMinimum) return false
            if (effectiveMaximum != null && count > effectiveMaximum) return false
            return true
        }

        @Synchronized private fun compute(index: Int, fetch: PicksFetch, cancellation: Cancellation): JsonObject {
            if (index != nextIndex) throw IOException("Popular picks page expired. Refresh the search.")
            var working = state.copy()
            val candidates = linkedMapOf<Long, JsonObject>()
            val overflow = linkedMapOf<Long, JsonObject>()
            fun addItem(item: JsonObject) {
                val id = item["id"]?.takeIf { it.isJsonPrimitive }?.asString?.toLongOrNull() ?: return
                if (id <= 0 || id in working.seen || id in candidates || id in overflow) return
                if (!matchesFilters(item)) return
                if (candidates.size < BATCH_SIZE * 2) candidates[id] = item else overflow[id] = item
            }
            fun add(body: JsonObject) {
                val items = body[route.itemsKey]?.takeIf { it.isJsonArray }?.asJsonArray
                    ?: throw IOException("Pixiv response has no ${route.itemsKey} array")
                for (element in items) {
                    if (!element.isJsonObject) continue
                    addItem(element.asJsonObject)
                }
            }
            if (!working.previewDone) {
                cancellation.check()
                try {
                    add(fetch(route.previewUrl(), cancellation))
                } catch (error: HttpStatusException) {
                    // Fall back to search when popular-preview rejects unsupported filters.
                    if (error.code !in listOf(400, 403, 404)) throw error
                }
                working = working.copy(previewDone = true)
            }
            working.buffer.forEach(::addItem)
            var requests = 0
            val previewHasResults = index == 0 && candidates.isNotEmpty()
            while (!previewHasResults && candidates.size < BATCH_SIZE * 2 && requests < MAX_REQUESTS) {
                val source = working.next ?: if (working.fallbackQueued) {
                    val fallback = route.fallbackUrl()
                    working = working.copy(next = fallback, fallbackQueued = false)
                    fallback
                } else break
                cancellation.check()
                if (source in working.visited) throw IOException("Pixiv repeated a popular picks page")
                val body = try {
                    fetch(source, cancellation)
                } catch (error: HttpStatusException) {
                    if (working.fallbackQueued && error.code == 400) {
                        working = working.copy(
                            next = route.fallbackUrl(),
                            fallbackQueued = false,
                            visited = working.visited + source,
                        )
                        requests++
                        continue
                    }
                    throw error
                }
                add(body)
                val next = body["next_url"]?.takeUnless { it.isJsonNull }?.asString
                if (next != null && (!safeSource(next, route.path) || next == source || next in working.visited)) {
                    throw IOException("Invalid Pixiv search continuation")
                }
                working = working.copy(next = next, visited = working.visited + source)
                requests++
            }
            if (candidates.isEmpty() && (working.next != null || working.fallbackQueued)) {
                // Retry scans the next source pages without relaxing the user's minimum.
                state = working
                throw IOException("No works meet the bookmark minimum in these pages. Retry to search further.")
            }
            val ranked = candidates.values.sortedWith(
                compareByDescending<JsonObject> { it["total_bookmarks"].asInt }.thenByDescending { it["id"].asLong }
            )
            val selected = ranked.take(BATCH_SIZE)
            working = working.copy(
                buffer = ranked.drop(BATCH_SIZE) + overflow.values,
                seen = working.seen + selected.map { it["id"].asLong },
            )
            cancellation.check()
            state = working
            nextIndex++
            val more = nextIndex < MAX_PAGES &&
                (working.next != null || working.fallbackQueued || working.buffer.isNotEmpty())
            return JsonObject().apply {
                add(route.itemsKey, JsonArray().also { array -> selected.forEach(array::add) })
                if (more) addProperty("next_url", encode(route.path, mapOf("nexalloy_picks" to id, "nexalloy_page" to nextIndex.toString())))
                else add("next_url", JsonNull.INSTANCE)
            }
        }
    }

    private data class State(
        val previewDone: Boolean,
        val next: String?,
        val fallbackQueued: Boolean,
        val buffer: List<JsonObject>,
        val seen: Set<Long>,
        val visited: Set<String>,
    )

    private data class Route(val path: String, val query: Map<String, String>) {
        val itemsKey get() = if (path.endsWith("/illust")) "illusts" else "novels"
        val queryBookmarkMin: Int? get() = query["bookmark_num_min"]?.toIntOrNull()?.coerceAtLeast(0)
        val queryBookmarkMax: Int? get() = query["bookmark_num_max"]?.toIntOrNull()?.coerceAtLeast(0)

        fun allowedTypes(): Set<String>? {
            if (!path.endsWith("/illust")) return null
            return when (query["content_type"]) {
                "illust" -> setOf("illust")
                "manga" -> setOf("manga")
                "ugoira" -> setOf("ugoira")
                "illust_and_ugoira" -> setOf("illust", "ugoira")
                else -> null
            }
        }

        fun previewUrl(): String = encode(
            path.replace("/search/", "/search/popular-preview/"),
            query.filterKeys { it in PREVIEW_PARAMS },
        )

        fun tagUrl(minimum: Int): String? {
            if (query["search_target"] == "title_and_caption") return null
            val rawWord = query.getValue("word").trim()
            if (rawWord.contains("users入り")) return null
            // Compact substring tokens avoid Pixiv's query length / OR clause limits while
            // matching all higher bookmark tiers under partial_match_for_tags.
            val suffix = when {
                minimum >= 10000 -> "0000users入り"
                minimum >= 5000 -> "(5000users入り OR 0000users入り)"
                minimum >= 1000 -> "000users入り"
                minimum >= 500 -> "(500users入り OR 000users入り)"
                minimum in 1..499 -> "users入り"
                else -> "000users入り"
            }
            val cleanQuery = query.filterKeys { it !in CLIENT_ONLY_PARAMS }
            return encode(
                path,
                cleanQuery + mapOf(
                    "word" to "$rawWord $suffix",
                    "sort" to "date_desc",
                    "search_target" to "partial_match_for_tags",
                ),
            )
        }

        fun fallbackUrl(): String {
            val cleanQuery = query.filterKeys { it !in CLIENT_ONLY_PARAMS }
            return encode(path, cleanQuery + mapOf("sort" to "date_desc"))
        }
    }

    private companion object {
        const val CACHE_LIFETIME = 15 * 60 * 1000L
        const val MAX_SEARCHES = 4
        const val CACHED_PAGES = 8
        const val MAX_PAGES = 256
        const val MAX_REQUESTS = 6
        const val BATCH_SIZE = 30

        val POPULAR_SORTS = setOf("popular_desc", "popular_male_desc", "popular_female_desc")
        val PREVIEW_PARAMS = setOf(
            "word",
            "search_target",
            "search_ai_type",
            "start_date",
            "end_date",
            "filter",
            "include_translated_tag_results",
            "merge_plain_keyword_results",
        )
        // Parameters gated on Pixiv Premium by the server that we enforce client-side instead.
        val CLIENT_ONLY_PARAMS = setOf("bookmark_num_min", "bookmark_num_max")

        fun safeSource(url: String, path: String): Boolean = try {
            val uri = URI(url)
            uri.scheme == "https" && uri.host == "app-api.pixiv.net" && uri.port in listOf(-1, 443) && uri.userInfo == null && uri.path == path
        } catch (_: Exception) { false }

        fun route(url: String): Route? {
            return try {
                val uri = URI(url)
                if (uri.path !in listOf("/v1/search/illust", "/v1/search/novel") || !safeSource(url, uri.path)) return null
                val query = linkedMapOf<String, String>()
                for (part in uri.rawQuery.orEmpty().split('&')) {
                    if (part.isEmpty()) continue
                    val entry = part.split('=', limit = 2)
                    query[URLDecoder.decode(entry[0], "UTF-8")] = URLDecoder.decode(entry.getOrElse(1) { "" }, "UTF-8")
                }
                if (query.containsKey("nexalloy_picks")) return Route(uri.path, query)
                if (query["sort"] !in POPULAR_SORTS || query["word"].isNullOrBlank()) return null
                val start = query["start_date"]?.takeIf(String::isNotEmpty)?.let(LocalDate::parse)
                val end = query["end_date"]?.takeIf(String::isNotEmpty)?.let(LocalDate::parse)
                if (start != null && end != null && start > end) return null
                val min = query["bookmark_num_min"]?.takeIf(String::isNotEmpty)?.toIntOrNull()
                val max = query["bookmark_num_max"]?.takeIf(String::isNotEmpty)?.toIntOrNull()
                if (query["bookmark_num_min"]?.isNotEmpty() == true && (min == null || min < 0)) return null
                if (query["bookmark_num_max"]?.isNotEmpty() == true && (max == null || max < 0)) return null
                if (min != null && max != null && min > max) return null
                Route(uri.path, query.filterValues(String::isNotEmpty))
            } catch (_: IllegalArgumentException) {
                null
            } catch (_: DateTimeParseException) {
                null
            }
        }

        fun encode(path: String, query: Map<String, String>) = "https://app-api.pixiv.net$path?" + query.entries.joinToString("&") {
            "${URLEncoder.encode(it.key, "UTF-8")}=${URLEncoder.encode(it.value, "UTF-8")}"
        }
    }
}
