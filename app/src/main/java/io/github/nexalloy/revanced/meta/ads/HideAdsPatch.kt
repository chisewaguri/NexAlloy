package io.github.nexalloy.revanced.meta.ads

import de.robv.android.xposed.XC_MethodReplacement
import io.github.nexalloy.PatchExecutor
import io.github.nexalloy.hookMethod
import io.github.nexalloy.patch

private fun PatchExecutor.hideCommentAdsAndCards() {
    val fields = listOfNotNull(
        runCatching { ::commentAdsFlag.field }.getOrNull(),
        runCatching { ::adCardType.field }.getOrNull(),
        runCatching { ::organicCardType.field }.getOrNull(),
    )
    fields.forEach { it.isAccessible = true }
    fields.groupBy { it.declaringClass }.forEach { (owner, ownerFields) ->
        owner.declaredConstructors.filterNot { it.isSynthetic }.forEach { constructor ->
            constructor.hookMethod {
                after {
                    if (it.hasThrowable()) return@after
                    ownerFields.forEach { field ->
                        if (field.type == Boolean::class.javaPrimitiveType) {
                            field.setBoolean(it.thisObject, false)
                        } else {
                            field.set(it.thisObject, null)
                        }
                    }
                }
            }
        }
    }
}

val HideAds = patch(
    name = "Hide ads",
) {
    ::adInjectorFingerprint.hookMethod(XC_MethodReplacement.returnConstant(false))
    hideCommentAdsAndCards()
}