package com.northfield.nocktune.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.nocktune.BuildConfig
import com.northfield.nocktune.data.ai.PaperTuneDiagnosis
import com.northfield.nocktune.data.local.AppPreferences
import com.northfield.nocktune.data.local.ArrowBuildEntity
import com.northfield.nocktune.data.local.BowSetupEntity
import com.northfield.nocktune.data.local.TargetSessionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncStatus(
    val isFirebaseInitialized: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userUid: String? = null,
    val isSyncing: Boolean = false,
    val lastMessage: String? = null,
)

class CloudSyncRepository(private val context: Context) {

    private val appContext = context.applicationContext

    fun isFirebaseReady(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun tenantAuthOrNull(): FirebaseAuth? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun namedFirestoreOrNull(): FirebaseFirestore? {
        if (!isFirebaseReady()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun currentStatus(): CloudSyncStatus {
        val ready = isFirebaseReady()
        val user = tenantAuthOrNull()?.currentUser
        return CloudSyncStatus(
            isFirebaseInitialized = ready,
            isSignedIn = user != null,
            userEmail = user?.email ?: user?.displayName,
            userUid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<CloudSyncStatus> =
        withContext(Dispatchers.IO) {
            val auth = tenantAuthOrNull()
                ?: return@withContext Result.failure(IllegalStateException("Cloud sync is unavailable in offline build."))

            val webClientIdRes = appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
            if (webClientIdRes == 0) {
                return@withContext Result.failure(
                    IllegalStateException("Google OAuth web client ID not configured for this build."),
                )
            }
            val webClientId = appContext.getString(webClientIdRes)

            runCatching {
                val credentialManager = CredentialManager.create(activityContext)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(activityContext, request)
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                auth.signInWithCredential(firebaseCred).await()
                currentStatus().copy(lastMessage = "Signed in to tenant ${BuildConfig.FIREBASE_TENANT_ID}")
            }
        }

    fun signOut() {
        tenantAuthOrNull()?.signOut()
    }

    suspend fun syncRecordsToCloud(
        bows: List<BowSetupEntity>,
        arrows: List<ArrowBuildEntity>,
        sessions: List<TargetSessionEntity>,
        prefs: AppPreferences,
    ): Result<String> = withContext(Dispatchers.IO) {
        val auth = tenantAuthOrNull()
            ?: return@withContext Result.failure(IllegalStateException("Firebase not initialized."))
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in first to sync cloud backups."))
        val db = namedFirestoreOrNull()
            ?: return@withContext Result.failure(IllegalStateException("Firestore unavailable."))

        runCatching {
            val userDoc = db.collection("users").document(uid)
            bows.forEach { bow ->
                userDoc.collection("records").document("bow_setups")
                    .collection("items").document(bow.id)
                    .set(
                        mapOf(
                            "id" to bow.id,
                            "name" to bow.name,
                            "bowType" to bow.bowType,
                            "drawWeightLbs" to bow.drawWeightLbs,
                            "drawLengthIn" to bow.drawLengthIn,
                            "iboSpeedFps" to bow.iboSpeedFps,
                            "braceHeightIn" to bow.braceHeightIn,
                            "letOffPct" to bow.letOffPct,
                            "sightRadiusIn" to bow.sightRadiusIn,
                            "clicksPerInchAt20Yd" to bow.clicksPerInchAt20Yd,
                            "updatedAtEpochMs" to bow.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            arrows.forEach { arrow ->
                userDoc.collection("records").document("arrow_builds")
                    .collection("items").document(arrow.id)
                    .set(
                        mapOf(
                            "id" to arrow.id,
                            "bowId" to arrow.bowId,
                            "name" to arrow.name,
                            "shaftLengthIn" to arrow.shaftLengthIn,
                            "shaftGpi" to arrow.shaftGpi,
                            "shaftSpine" to arrow.shaftSpine,
                            "pointGrains" to arrow.pointGrains,
                            "insertGrains" to arrow.insertGrains,
                            "vanesGrains" to arrow.vanesGrains,
                            "nockWrapGrains" to arrow.nockWrapGrains,
                            "useAutoBalance" to arrow.useAutoBalance,
                            "manualBalanceFromNockIn" to arrow.manualBalanceFromNockIn,
                            "updatedAtEpochMs" to arrow.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            sessions.forEach { s ->
                userDoc.collection("records").document("target_sessions")
                    .collection("items").document(s.id)
                    .set(
                        mapOf(
                            "id" to s.id,
                            "bowId" to s.bowId,
                            "distanceYards" to s.distanceYards,
                            "faceType" to s.faceType,
                            "impactsJson" to s.impactsJson,
                            "shotCount" to s.shotCount,
                            "totalScore" to s.totalScore,
                            "meanRadiusIn" to s.meanRadiusIn,
                            "extremeSpreadIn" to s.extremeSpreadIn,
                            "createdAtEpochMs" to s.createdAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            userDoc.collection("preferences").document("app")
                .set(
                    mapOf(
                        "activeBowId" to prefs.activeBowId,
                        "activeArrowId" to prefs.activeArrowId,
                        "unitIsMeters" to prefs.unitIsMeters,
                        "mark20YdMm" to prefs.mark20YdMm,
                        "mark60YdMm" to prefs.mark60YdMm,
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                    ),
                    SetOptions.merge(),
                ).await()

            "Synced ${bows.size} bows, ${arrows.size} arrows, ${sessions.size} sessions to ${BuildConfig.FIRESTORE_DATABASE_ID}."
        }
    }

    suspend fun logAiHistory(diagnosis: PaperTuneDiagnosis) = withContext(Dispatchers.IO) {
        val uid = tenantAuthOrNull()?.currentUser?.uid ?: return@withContext
        val db = namedFirestoreOrNull() ?: return@withContext
        runCatching {
            val id = "ai-${System.currentTimeMillis()}"
            db.collection("users").document(uid)
                .collection("ai_history").document(id)
                .set(
                    mapOf(
                        "tearDirection" to diagnosis.tearDirection,
                        "severity" to diagnosis.severity,
                        "restAdjustment" to diagnosis.restAdjustment,
                        "camOrBraceGuidance" to diagnosis.camOrBraceGuidance,
                        "broadheadBiasSummary" to diagnosis.broadheadBiasSummary,
                        "createdAtEpochMs" to System.currentTimeMillis(),
                    ),
                ).await()
        }
    }
}
