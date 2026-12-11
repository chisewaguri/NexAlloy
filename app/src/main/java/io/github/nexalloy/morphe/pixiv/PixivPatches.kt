package io.github.nexalloy.morphe.pixiv

import android.accounts.Account
import android.accounts.AccountManager
import de.robv.android.xposed.XC_MethodReplacement
import de.robv.android.xposed.XposedBridge
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicReference

const val POPULAR_PICKS_MIN_BOOKMARKS = "pixiv_popular_min_bookmarks"

val UnlockPremium = patch(
    name = "Unlock premium",
    description = "Unlocks pixiv Premium features that the app checks locally. " +
        "Enable Free popular search alongside it so the Popular tab returns results without a subscription.",
) {
    OAuthUserIsPremiumFingerprint.hookMethod(XC_MethodReplacement.returnConstant(true))

    val isPremiumField = runCatching { ::accountSessionIsPremiumField.field }.getOrNull()
    val sessionRef = AtomicReference<WeakReference<Any>?>(null)

    AccountSessionCtorFingerprint.memberOrNull?.hookMethod {
        after { param ->
            val session = param.thisObject ?: return@after
            sessionRef.set(WeakReference(session))
            isPremiumField?.setBoolean(session, true)
        }
    }

    // The signed-in user's premium flag is restored from AccountManager on startup and
    // overwritten by billing refreshes via setUserData("isPremium", ...).
    AccountManager::class.java.getMethod("getUserData", Account::class.java, String::class.java).hookMethod {
        before { if (it.args[1] == "isPremium") it.result = "true" }
    }
    AccountManager::class.java.getMethod(
        "setUserData", Account::class.java, String::class.java, String::class.java,
    ).hookMethod {
        before {
            if (it.args[1] == "isPremium") {
                it.args[2] = "true"
                sessionRef.get()?.get()?.let { session -> isPremiumField?.setBoolean(session, true) }
            }
        }
    }
}

val FreePopularSearchPatch = patch(
    name = "Free popular search",
    description = "Shows Pixiv's preview first, then popular tagged works and recent search results ranked by bookmark count.",
    use = true,
) {
    dependsOn(UnlockPremium)
    val preferences = xposed.getRemotePreferences(lpparam.packageName)
    val search = FreePopularSearch(classLoader, minimumBookmarks = {
        preferences.getString(POPULAR_PICKS_MIN_BOOKMARKS, "0")?.toIntOrNull()?.coerceAtLeast(0) ?: 0
    })
    OkHttpNewCallFingerprint.hookMethod {
        before { param ->
            if (search.matches(param.args[0])) {
                val newCall = param.method
                val client = search.wrapClient(param.thisObject) { originalClient, request ->
                    XposedBridge.invokeOriginalMethod(newCall, originalClient, arrayOf(request))!!
                }
                param.result = XposedBridge.invokeOriginalMethod(newCall, client, param.args)
            }
        }
    }
}

private val LimitHomePagination = patch(
    name = "Disable home illustration pagination",
    description = "Keeps the first page of home illustration and manga recommendations.",
    use = false,
) {
    HomeIllustrationsNextUrlFingerprint.hookMethod(XC_MethodReplacement.returnConstant(null))
}

private val HideHomeRecommendations = patch(
    name = "Hide home illustration recommendations",
    description = "Removes recommended illustrations and manga from Home while keeping rankings.",
    use = false,
) {
    val illustrations = HomeIllustrationsFingerprint.member
    dependsOn(LimitHomePagination)
    illustrations.hookMethod(XC_MethodReplacement.returnConstant(emptyList<Any>()))
}

val PixivPatches = arrayOf(UnlockPremium, FreePopularSearchPatch, LimitHomePagination, HideHomeRecommendations)
