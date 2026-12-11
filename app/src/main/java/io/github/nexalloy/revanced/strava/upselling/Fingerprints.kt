package io.github.nexalloy.revanced.strava.upselling

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.opcode

private const val GENERIC_LAYOUT_ENTRY = "Lcom/strava/modularframework/data/GenericLayoutEntry;"
private const val GENERIC_LAYOUT_MODULE = "Lcom/strava/modularframework/data/GenericLayoutModule;"

internal object GetModulesFingerprint : Fingerprint(
    definingClass = GENERIC_LAYOUT_ENTRY,
    name = "getModules",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    filters = listOf(opcode(Opcode.IGET_OBJECT)),
)

internal object GetGenericLayoutModulesFingerprint : Fingerprint(
    definingClass = GENERIC_LAYOUT_ENTRY,
    name = "getGenericLayoutModules",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    filters = listOf(opcode(Opcode.IGET_OBJECT)),
)

internal object GetChildrenEntriesFingerprint : Fingerprint(
    definingClass = GENERIC_LAYOUT_ENTRY,
    name = "getChildrenEntries",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object GenericLayoutModuleGetTypeFingerprint : Fingerprint(
    definingClass = GENERIC_LAYOUT_MODULE,
    name = "getType",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object GenericLayoutModuleGetElementFingerprint : Fingerprint(
    definingClass = GENERIC_LAYOUT_MODULE,
    name = "getElement",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object PromoOverlayValidImageFingerprint : Fingerprint(
    definingClass = "Lcom/strava/dorado/data/PromoOverlay;",
    name = "containsValidImageLink",
    returnType = "Z",
    parameters = listOf("L"),
)

internal object ShowBottomSheetUpsellFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Landroidx/fragment/app/FragmentManager;",
        "Lcom/strava/subscriptions/data/models/SubscriptionsUpsellLocation;",
    ),
    strings = listOf("upsell_bottom_sheet"),
)
