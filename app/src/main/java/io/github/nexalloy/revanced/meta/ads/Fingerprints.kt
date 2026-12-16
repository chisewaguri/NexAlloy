package io.github.nexalloy.revanced.meta.ads

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.InstructionLocation.MatchAfterWithin
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.fieldAccess
import io.github.nexalloy.morphe.findFieldDirect
import io.github.nexalloy.morphe.findMethodDirect
import io.github.nexalloy.morphe.string
import io.github.nexalloy.morphe.strings

val adInjectorFingerprint = findMethodDirect {
    findMethod {
        matcher {
            strings("Is ad pod")
        }
    }.single()
}

private fun commentSettingField(key: String, type: String, opcode: Opcode) = findFieldDirect {
    Fingerprint(
        filters = listOf(
            string(key),
            fieldAccess(type = type, opcode = opcode, location = MatchAfterWithin(5))
        )
    ).instructionMatches.last().instruction.fieldRef!!
}

internal val commentAdsFlag = commentSettingField("enable_comment_ads", "Z", Opcode.IGET_BOOLEAN)
internal val adCardType = commentSettingField("ad_card_type", "Ljava/lang/String;", Opcode.IGET_OBJECT)
internal val organicCardType = commentSettingField("organic_card_type", "Ljava/lang/String;", Opcode.IGET_OBJECT)