package io.github.nexalloy.morphe.pixiv

import io.github.nexalloy.morphe.Fingerprint
import io.github.nexalloy.morphe.InstructionLocation.MatchAfterImmediately
import io.github.nexalloy.morphe.Opcode
import io.github.nexalloy.morphe.StrictQuery
import io.github.nexalloy.morphe.fieldAccess
import io.github.nexalloy.morphe.findFieldDirect
import io.github.nexalloy.morphe.methodCall
import io.github.nexalloy.morphe.opcode
import org.luckypray.dexkit.result.FieldUsingType

private const val OAUTH_USER = "Ljp/pxv/android/domain/auth/entity/OAuthUser;"
private const val HOME_ILLUSTS = "Ljp/pxv/android/data/home/remote/dto/HomeIllustsResponse;"

internal object OAuthUserIsPremiumFingerprint : Fingerprint(
    definingClass = OAUTH_USER,
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = OAUTH_USER, name = "isPremium", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object AccountSessionCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/accounts/AccountManager;", "L"),
    strings = listOf("isPremium"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/accounts/AccountManager;",
            name = "getUserData",
            returnType = "Ljava/lang/String;",
        ),
    ),
)

internal val accountSessionIsPremiumField = findFieldDirect {
    val ctor = AccountSessionCtorFingerprint.match().method
    val owner = ctor.declaredClass!!.descriptor
    val writes = ctor.usingFields.filter {
        it.usingType == FieldUsingType.Write &&
            it.field.declaredClass.descriptor == owner &&
            it.field.type.descriptor == "Z"
    }
    // In AccountSession.<init>, isPremium is the first boolean field populated from getUserData("isPremium").
    writes.first().field
}

internal object OkHttpNewCallFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient;",
    name = "newCall",
    returnType = "Lokhttp3/Call;",
    parameters = listOf("Lokhttp3/Request;"),
)

internal object PreviewResponseBodyFactoryFingerprint : Fingerprint(
    definingClass = "Lokhttp3/ResponseBody;",
    name = "create",
    returnType = "Lokhttp3/ResponseBody;",
    parameters = listOf("Ljava/lang/String;", "Lokhttp3/MediaType;"),
)

internal object HomeIllustrationsFingerprint : Fingerprint(
    definingClass = HOME_ILLUSTS,
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = HOME_ILLUSTS, name = "illusts", opcode = Opcode.IGET_OBJECT),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately())
    ),
)

@StrictQuery
internal object HomeIllustrationsNextUrlFingerprint : Fingerprint(
    definingClass = HOME_ILLUSTS,
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = HOME_ILLUSTS, name = "nextUrl", opcode = Opcode.IGET_OBJECT),
        opcode(Opcode.RETURN_OBJECT, MatchAfterImmediately())
    ),
)
