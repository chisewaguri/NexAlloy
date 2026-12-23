package io.github.nexalloy.morphe.instagram.distraction

import io.github.nexalloy.RequireAppVersion
import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.InstructionLocation.MatchAfterWithin
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.fieldAccess
import io.github.nexalloy.morphe.findFieldDirect
import io.github.nexalloy.morphe.findFieldFromToString
import io.github.nexalloy.morphe.findFieldListDirect
import io.github.nexalloy.morphe.findMethodDirect
import io.github.nexalloy.morphe.findMethodListDirect
import io.github.nexalloy.morphe.instanceOf
import io.github.nexalloy.morphe.methodCall
import io.github.nexalloy.morphe.opcodeEnum
import io.github.nexalloy.morphe.string
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.result.FieldData

private const val SESSION = "Lcom/instagram/common/session/UserSession;"
private const val MEDIA = "Lcom/instagram/feed/media/Media;"
private const val CLIPS_LANE_HANDLER = "clipslane/ClipsLaneUrlHandlerActivity"
private val clipsHandlerPackages = listOf(
    "com/instagram/clips/urlhandlers", "com/instagram/urlhandlers", "instagram/features/clips/urlhandlers"
)
private val dedicatedClipsHandlers = listOf(
    "clipschaining/IgClipsChainingUrlHandlerActivity", CLIPS_LANE_HANDLER, "clipsapp/ClipsAppUrlHandlerActivity"
)
internal val clipsUrlHandlerClasses = clipsHandlerPackages.flatMap { pkg ->
    dedicatedClipsHandlers.map { "$pkg/$it".replace('/', '.') }
}

internal object HomeResponseFingerprint : Fingerprint(
    name = "unsafeParseFromJson",
    strings = listOf("feed_items", "auto_load_more_enabled", "more_available")
)

// Decides whether Home appends recommended posts after the organic feed ends.
internal object FeedRecsTriggerFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Z",
    parameters = listOf("L", "L"),
    strings = listOf("feed_recs"),
    filters = listOf(methodCall(smali = "Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z"))
)

internal object HomeViewCreatedFingerprint : Fingerprint(
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
    strings = listOf("MainFeedFragment.onViewCreated")
)

private object ExploreCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("ExploreFragment.setupGrid")
)

internal object ExploreViewCreatedFingerprint : Fingerprint(
    classFingerprint = ExploreCreateFingerprint,
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;")
)

internal object ExploreResponseFingerprint : Fingerprint(
    name = "unsafeParseFromJson",
    strings = listOf("clusters", "session_paging_token")
)

private fun responseField(parser: Fingerprint, key: String, type: String, opcode: Opcode) =
    findFieldDirect {
        Fingerprint(
            classFingerprint = parser,
            name = "unsafeParseFromJson",
            filters = listOf(string(key), fieldAccess(type = type, opcode = opcode, location = MatchAfterWithin(45)))
        ).matchAllOrNull()?.single()?.instructionMatches?.last()?.instruction?.fieldRef
            ?: encodedResponseField(parser, key, type, opcode)
    }

// Some builds load a JSON key from an obfuscated string table instead of a string constant.
// The table can hold strings DexKit cannot decode, so find the table by key and the field by the call.
context(dexkit: DexKitBridge)
private fun encodedResponseField(parser: Fingerprint, key: String, type: String, opcode: Opcode): FieldData {
    val code = parser().instructions
    val tables = Fingerprint(isStatic = true, returnType = "Ljava/lang/String;", parameters = listOf("I"), strings = listOf(key))
        .matchAll().map { it.method.descriptor }
    return code.mapIndexedNotNull { index, call ->
        if (call.methodRef?.descriptor !in tables) return@mapIndexedNotNull null
        code.drop(index).take(46).firstOrNull { it.opcodeEnum in fieldWrites }
            ?.takeIf { it.opcodeEnum == opcode && it.fieldRef?.typeSign == type }?.fieldRef
    }.distinctBy { it.descriptor }.single()
}

private val fieldWrites = setOf(Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN)

internal val homeItems = responseField(HomeResponseFingerprint, "feed_items", "Ljava/util/List;", Opcode.IPUT_OBJECT)
internal val homeMoreAvailable = responseField(HomeResponseFingerprint, "more_available", "Z", Opcode.IPUT_BOOLEAN)
internal val homeAutoLoadMore = responseField(HomeResponseFingerprint, "auto_load_more_enabled", "Z", Opcode.IPUT_BOOLEAN)
internal val exploreItems = responseField(ExploreResponseFingerprint, "sectional_items", "Ljava/util/List;", Opcode.IPUT_OBJECT)
internal val exploreClusters = responseField(ExploreResponseFingerprint, "clusters", "Ljava/util/List;", Opcode.IPUT_OBJECT)
internal val exploreMoreAvailable = responseField(ExploreResponseFingerprint, "more_available", "Z", Opcode.IPUT_BOOLEAN)

internal val homeRequestParameters = findFieldDirect {
    Fingerprint(
        strings = listOf("FEED_REQUEST_SENT", "pagination_source"),
        filters = listOf(
            string("FEED_REQUEST_SENT"),
            fieldAccess(type = "Ljava/util/Map;", opcode = Opcode.IGET_OBJECT),
            string("pagination_source", location = MatchAfterWithin(2)),
            methodCall(smali = "Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;",
                location = MatchAfterWithin(2))
        )
    ).instructionMatches[1].instruction.fieldRef!!
}

internal object FeedItemSerializerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L"),
    strings = listOf("media_or_ad", "clips_netego", "suggested_top_accounts")
)

context(dexkit: DexKitBridge)
private fun itemField(key: String, type: String = "L") =
    Fingerprint(
        classFingerprint = FeedItemSerializerFingerprint,
        returnType = "V",
        parameters = listOf("L", "L"),
        filters = listOf(
            fieldAccess(type = type, opcode = Opcode.IGET_OBJECT),
            string(key, location = MatchAfterWithin(2))
        )
    ).matchAllOrNull()?.single()?.instructionMatches?.first()?.instruction?.fieldRef
        ?: encodedSuggestionField(key)

context(dexkit: DexKitBridge)
private fun encodedSuggestionField(key: String): FieldData {
    val serializer = FeedItemSerializerFingerprint()
    val itemClass = serializer.paramTypeNames.last()
    val code = serializer.instructions
    val reads = code.windowed(3).mapIndexedNotNull { index, (guard, id, call) ->
        val decoder = call.methodRef
        if (guard.opcodeEnum != Opcode.IF_EQZ || id.literal == null || call.opcodeEnum != Opcode.INVOKE_STATIC ||
            decoder?.paramTypeNames != listOf("int") || decoder.returnTypeName != "java.lang.String" ||
            call.registerOrNull(0) != id.registerOrNull(0)
        ) return@mapIndexedNotNull null

        val register = guard.register(0)
        val fieldRead = code.getOrNull(index - 1)?.takeIf { it.writeRegister == register }
            ?: code.getOrNull(index - 2)
        val field = fieldRead?.fieldRef
        if (fieldRead?.opcodeEnum == Opcode.IGET_OBJECT && fieldRead.writeRegister == register &&
            field?.className == itemClass
        ) Triple(field, id.literal, decoder.descriptor) else null
    }
    val decoder = reads.map { it.third }.distinct().mapNotNull { dexkit.getMethodData(it) }
        .single { key in it.usingStrings }
    val instructions = decoder.instructions
    check(instructions.first().opcodeEnum == Opcode.PACKED_SWITCH)
    // The string table emits its default branch first, followed by cases descending to ID zero.
    val cases = instructions.drop(3).takeWhile { it.opcodeEnum != Opcode.NOP }.chunked(2)
    check(cases.all { it.size == 2 && it[0].string != null && it[1].opcodeEnum == Opcode.RETURN_OBJECT })
    val id = cases.asReversed().indexOfFirst { it[0].string == key }.toLong()
    check(id >= 0)
    return reads.single { it.second == id && it.third == decoder.descriptor }.first
}

internal val feedItemMedia = findFieldDirect { itemField("media_or_ad") }
internal val feedItemEndOfFeed = findFieldDirect { itemField("end_of_feed_demarcator") }
internal val feedItemClips = findFieldDirect { itemField("clips_netego") }
internal val feedItemAccountSuggestions = findFieldListDirect {
    listOf(
        "suggested_users", "suggested_top_accounts", "suggested_producers",
        "suggested_producers_v2", "suggested_businesses", "suggested_close_friends"
    ).map { itemField(it) }
}

context(dexkit: DexKitBridge)
private fun mediaGetter(key: String, returnType: String = "Ljava/lang/String;") =
    listOf(feedItemMedia(dexkit).type!!.descriptor, MEDIA, "Lcom/instagram/feed/media/LiveTreeMediaDict;")
        .distinct()
        .firstNotNullOf { owner ->
            Fingerprint(
                definingClass = owner,
                returnType = returnType,
                parameters = emptyList(),
                strings = listOf(key)
            ).matchAllOrNull()?.single()?.method
        }

context(dexkit: DexKitBridge)
private fun mediaDictField(key: String, type: String = "Ljava/lang/String;"): FieldData {
    val mediaClass = feedItemMedia(dexkit).type
    val dictTypes = mediaClass.fields.mapNotNull { it.type.descriptor }.distinct()
    return dictTypes.firstNotNullOf { dict ->
        Fingerprint(
            definingClass = dict,
            filters = listOf(
                string(key),
                fieldAccess(definingClass = dict, type = type, opcode = Opcode.IGET_OBJECT, location = MatchAfterWithin(3)),
            ),
        ).matchAllOrNull()?.singleOrNull()?.instructionMatches?.last()?.instruction?.fieldRef
            ?: Fingerprint(
                definingClass = dict,
                filters = listOf(
                    fieldAccess(definingClass = dict, type = type, opcode = Opcode.IGET_OBJECT),
                    string(key, location = MatchAfterWithin(4)),
                ),
            ).matchAllOrNull()?.singleOrNull()?.instructionMatches?.first()?.instruction?.fieldRef
    }
}

@get:RequireAppVersion(maxVersion = "457.999.999.999.999")
internal val mediaProductType = findMethodDirect { mediaGetter("product_type") }
@get:RequireAppVersion(maxVersion = "457.999.999.999.999")
internal val mediaInventorySource = findMethodDirect { mediaGetter("inventory_source") }
@get:RequireAppVersion(maxVersion = "457.999.999.999.999")
internal val mediaRepostInfo = findMethodDirect { mediaGetter("repost_info", "L") }

@get:RequireAppVersion(minVersion = "458.0.0.0.0")
internal val mediaDictProductType = findFieldDirect { mediaDictField("product_type") }
@get:RequireAppVersion(minVersion = "458.0.0.0.0")
internal val mediaDictInventorySource = findFieldDirect { mediaDictField("inventory_source") }
@get:RequireAppVersion(minVersion = "458.0.0.0.0")
internal val mediaDictRepostInfo = findFieldDirect { mediaDictField("repost_info", "L") }

private object NavigationTabFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("fragment_feed", "fragment_clips", "fragment_search")
)

internal val navigationTabs = findMethodDirect {
    val tab = NavigationTabFingerprint().declaredClass!!.descriptor
    Fingerprint(
        parameters = listOf(SESSION, "Z"),
        returnType = "Ljava/util/List;",
        filters = listOf(methodCall(definingClass = tab, parameters = listOf("Ljava/lang/String;"), returnType = tab))
    )()
}

internal object ProfileTabsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("L"),
    strings = listOf("profile_media_grid", "profile_clips", "profile_tagged_media_photos_of_you")
)

private object ClipsViewerConfigToStringFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/clips/intf/ClipsViewerConfig;",
    name = "toString",
    strings = listOf("ClipsViewerConfig(clipsViewerSource=")
)

internal val clipsViewerTailLoadsDisabled = findFieldDirect {
    ClipsViewerConfigToStringFingerprint().findFieldFromToString("shouldForceDisableTailLoads=")
}
internal val clipsViewerExtraPagination = findFieldListDirect {
    val toString = ClipsViewerConfigToStringFingerprint()
    listOf("enableClipsBackwardsPagination=", "enableClipsDualPagination=").map { toString.findFieldFromToString(it) }
}

internal val dedicatedClipsUrlHandlers = findMethodListDirect {
    dedicatedClipsHandlers.map { handler ->
        clipsHandlerPackages.firstNotNullOfOrNull { pkg ->
            Fingerprint(
                definingClass = "L$pkg/$handler;",
                returnType = "V",
                parameters = listOf("Landroid/os/Bundle;", "Landroid/os/Bundle;", SESSION)
            ).matchAllOrNull()?.single()?.method
        } ?: run {
            check(handler == CLIPS_LANE_HANDLER)
            Fingerprint(
                definingClass = "Lcom/instagram/urlhandler/UserSessionUrlHandlerActivity;",
                isStatic = true,
                returnType = "V",
                parameters = listOf("L", SESSION, "L", "Landroid/os/Bundle;"),
                filters = listOf(instanceOf("Lcom/instagram/clips/urlhandlers/$CLIPS_LANE_HANDLER;"))
            ).match().method
        }
    }
}
