package com.rubinakitchen.customer.ui

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.rubinakitchen.customer.BuildConfig

/**
 * Requests a Google ID token using Android Credential Manager.
 * The token is sent to the backend (/auth/google) for verification.
 */
suspend fun fetchGoogleIdToken(context: Context): Result<String> {
    val clientId = BuildConfig.GOOGLE_WEB_CLIENT_ID
    if (clientId.isBlank() || clientId.endsWith(".apps.googleusercontent.com").not()) {
        return Result.failure(
            IllegalStateException(
                "Google sign-in isn't configured yet. Add GOOGLE_WEB_CLIENT_ID in android/gradle.properties.",
            ),
        )
    }
    return try {
        val credentialManager = CredentialManager.create(context)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val response = credentialManager.getCredential(context, request)
        val credential = response.credential
        // Depending on the Android/Play Services version the Google credential can come
        // back either as a GoogleIdTokenCredential or as a generic CustomCredential with
        // the Google ID token type; handle both and parse the token bundle.
        val googleCredential: GoogleIdTokenCredential? = when {
            credential is GoogleIdTokenCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> credential

            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL ->
                try {
                    GoogleIdTokenCredential.createFrom(credential.data)
                } catch (e: GoogleIdTokenParsingException) {
                    return Result.failure(
                        IllegalStateException("Google sign-in returned an invalid token.", e),
                    )
                }

            else -> null
        }
        if (googleCredential != null && googleCredential.idToken.isNotBlank()) {
            Result.success(googleCredential.idToken)
        } else {
            Result.failure(IllegalStateException("Google account did not return an ID token."))
        }
    } catch (e: GetCredentialException) {
        Result.failure(IllegalStateException(e.message ?: "Google sign-in was cancelled."))
    } catch (e: Exception) {
        Result.failure(e)
    }
}
