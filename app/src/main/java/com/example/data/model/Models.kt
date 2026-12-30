package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "omwalimbe001@gmail.com"

enum class Playstyle(val displayName: String, val subtitle: String, val shortCode: String) {
    BALANCED("Balanced", "Versatile for BR & Clash Squad", "BAL"),
    RUSHER("Rusher", "Fast flicks for close-range SMG/SG", "RSH"),
    ONE_TAP("One-Tap", "High drag speed for Desert Eagle & M1887", "1TP"),
    SNIPER("Sniper", "Stable tracking for AWM, M82B & Kar98k", "SNP");

    companion object {
        fun safeValueOf(raw: String?): Playstyle =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BALANCED
    }
}

enum class SubmissionStatus(val label: String) {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    companion object {
        fun safeValueOf(raw: String?): SubmissionStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val selectedDeviceId: String? = null,
    val selectedRamGb: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeviceSpec(
    @DocumentId val id: String = "",
    val brand: String = "",
    val model: String = "",
    val ramOptionsGb: List<Long> = listOf(8L),
    val refreshRateHz: Long = 60L,
    val touchSamplingHz: Long = 120L,
    val screenInches: Double = 6.5,
    val chipset: String = "",
    val dpiHint: Long = 440L,
    val baseGeneralOffset: Long = 0L,
    val releaseYear: Long = 2024L,
    val source: String = "VERIFIED", // Local-only marker, never written to Firestore
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val fullName: String get() = "$brand $model"

    fun toFirestoreMap(isCreate: Boolean): Map<String, Any> {
        val base = mutableMapOf<String, Any>(
            "brand" to brand.trim().take(40),
            "model" to model.trim().take(80),
            "ramOptionsGb" to ramOptionsGb.map { it.coerceIn(2L, 24L) }.take(8).ifEmpty { listOf(8L) },
            "refreshRateHz" to refreshRateHz.coerceIn(60L, 240L),
            "touchSamplingHz" to touchSamplingHz.coerceIn(60L, 1000L),
            "screenInches" to screenInches.coerceIn(4.0, 8.5),
            "chipset" to chipset.trim().take(80),
            "dpiHint" to dpiHint.coerceIn(300L, 960L),
            "baseGeneralOffset" to baseGeneralOffset.coerceIn(-25L, 25L),
            "releaseYear" to releaseYear.coerceIn(2018L, 2027L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (isCreate) {
            base["createdAt"] = FieldValue.serverTimestamp()
        }
        return base
    }
}

data class SensitivityNumbers(
    val general: Int = 150,
    val redDot: Int = 140,
    val scope2x: Int = 125,
    val scope4x: Int = 110,
    val sniperScope: Int = 78,
    val freeLook: Int = 105
) {
    fun toClipboardText(deviceName: String, ramGb: Int, playstyle: Playstyle): String = buildString {
        appendLine("FREE FIRE SENSITIVITY HUB BY TGRNOTOM")
        appendLine("Device: $deviceName (${ramGb}GB RAM)")
        appendLine("Playstyle: ${playstyle.displayName}")
        appendLine("-----------------------------")
        appendLine("General: $general")
        appendLine("Red Dot: $redDot")
        appendLine("2X Scope: $scope2x")
        appendLine("4X Scope: $scope4x")
        appendLine("Sniper Scope: $sniperScope")
        appendLine("Free Look: $freeLook")
        appendLine("-----------------------------")
        append("Note: Suggested starting point only — fine-tune in Training Grounds.")
    }
}

data class GeneratedProfile(
    val device: DeviceSpec,
    val ramGb: Int,
    val playstyle: Playstyle,
    val numbers: SensitivityNumbers,
    val tuningTips: List<String>,
    val dpiSuggestion: Int
)

@Keep
@IgnoreExtraProperties
data class SavedProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val deviceId: String = "",
    val deviceName: String = "",
    val brand: String = "",
    val ramGb: Long = 8L,
    val refreshRateHz: Long = 120L,
    val touchSamplingHz: Long = 240L,
    val playstyle: String = Playstyle.BALANCED.name,
    val general: Long = 150L,
    val redDot: Long = 140L,
    val scope2x: Long = 125L,
    val scope4x: Long = 110L,
    val sniperScope: Long = 78L,
    val freeLook: Long = 105L,
    val notes: String? = null,
    val favorite: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedPlaystyle: Playstyle get() = Playstyle.safeValueOf(playstyle)
    val numbers: SensitivityNumbers
        get() = SensitivityNumbers(
            general = general.toInt(),
            redDot = redDot.toInt(),
            scope2x = scope2x.toInt(),
            scope4x = scope4x.toInt(),
            sniperScope = sniperScope.toInt(),
            freeLook = freeLook.toInt()
        )
}

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val deviceName: String = "",
    val brand: String = "",
    val ramGb: Long = 8L,
    val playstyle: String = Playstyle.BALANCED.name,
    val title: String = "",
    val body: String = "",
    val general: Long = 150L,
    val redDot: Long = 140L,
    val scope2x: Long = 125L,
    val scope4x: Long = 110L,
    val sniperScope: Long = 78L,
    val freeLook: Long = 105L,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedPlaystyle: Playstyle get() = Playstyle.safeValueOf(playstyle)
    val numbers: SensitivityNumbers
        get() = SensitivityNumbers(
            general = general.toInt(),
            redDot = redDot.toInt(),
            scope2x = scope2x.toInt(),
            scope4x = scope4x.toInt(),
            sniperScope = sniperScope.toInt(),
            freeLook = freeLook.toInt()
        )
}

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeviceSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val brand: String = "",
    val model: String = "",
    val ramGb: Long = 8L,
    val refreshRateHz: Long = 120L,
    val touchSamplingHz: Long = 240L,
    val notes: String? = null,
    val status: String = SubmissionStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: SubmissionStatus get() = SubmissionStatus.safeValueOf(status)
}

@Keep
@IgnoreExtraProperties
data class AppContent(
    @DocumentId val id: String = "",
    val headline: String = "PRECISION TUNING HUB",
    val announcement: String = "Over 70+ verified smartphones across 11 major brands. Treat every value as a starting point and refine in Training Grounds.",
    val featuredTip: String = "Higher refresh rates (120–144Hz) feel smoother with slightly lower drag tension. Adjust General in steps of 5.",
    val creatorNote: String = "Curated by TGRNOTOM • Community Edition",
    val updatedBy: String = "system",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CompareItem(
    val id: String,
    val label: String,
    val deviceName: String,
    val ramGb: Int,
    val playstyle: Playstyle,
    val numbers: SensitivityNumbers
)
