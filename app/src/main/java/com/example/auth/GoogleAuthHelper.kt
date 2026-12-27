package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.model.UserAccount
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

sealed interface AuthResult {
    data class Success(val account: UserAccount) : AuthResult
    data object Cancelled : AuthResult
    data class Error(val message: String) : AuthResult
}

object GoogleAuthHelper {

    fun currentAccount(): UserAccount? {
        val user = Firebase.auth.currentUser ?: return null
        return UserAccount(
            uid = user.uid,
            displayName = user.displayName ?: "CineNexus Member",
            email = user.email ?: "",
            photoUrl = user.photoUrl?.toString()
        )
    }

    suspend fun signInWithGoogle(context: Context): AuthResult {
        val activity = context.findActivity()
            ?: return AuthResult.Error("Sign-in requires an active screen context.")
        val webClientId = context.getString(R.string.default_web_client_id)
        if (webClientId.isBlank()) {
            return AuthResult.Error("Google Sign-In client ID is not configured.")
        }

        val credentialManager = CredentialManager.create(activity)
        val option = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
                val authRes = Firebase.auth.signInWithCredential(firebaseCred).await()
                val user = authRes.user
                if (user != null) {
                    AuthResult.Success(
                        UserAccount(
                            uid = user.uid,
                            displayName = user.displayName ?: googleIdCred.displayName ?: "CineNexus Member",
                            email = user.email ?: googleIdCred.id,
                            photoUrl = user.photoUrl?.toString() ?: googleIdCred.profilePictureUri?.toString()
                        )
                    )
                } else {
                    AuthResult.Error("Google sign-in completed without a Firebase user.")
                }
            } else {
                AuthResult.Error("Unexpected credential type returned.")
            }
        } catch (_: GetCredentialCancellationException) {
            AuthResult.Cancelled
        } catch (e: NoCredentialException) {
            AuthResult.Error("No Google account available on this device. Add a Google account in device Settings or continue as Guest.")
        } catch (e: GetCredentialException) {
            AuthResult.Error("Google Sign-In failed: ${e.localizedMessage ?: "try again"}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AuthResult.Error("Sign-in error: ${e.localizedMessage ?: "unknown error"}")
        }
    }

    suspend fun trySilentSignIn(context: Context): UserAccount? {
        currentAccount()?.let { return it }
        val activity = context.findActivity() ?: return null
        val webClientId = runCatching { context.getString(R.string.default_web_client_id) }.getOrDefault("")
        if (webClientId.isBlank()) return null

        val credentialManager = CredentialManager.create(activity)
        val silentOption = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            .setFilterByAuthorizedAccounts(true)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(silentOption)
            .build()

        return try {
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdCred = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
                val authRes = Firebase.auth.signInWithCredential(firebaseCred).await()
                val user = authRes.user ?: return null
                UserAccount(
                    uid = user.uid,
                    displayName = user.displayName ?: "CineNexus Member",
                    email = user.email ?: "",
                    photoUrl = user.photoUrl?.toString()
                )
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            Firebase.auth.signOut()
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
