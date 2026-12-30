package com.example.data.catalog

import com.example.data.model.DeviceSpec
import com.example.data.model.GeneratedProfile
import com.example.data.model.Playstyle
import com.example.data.model.SensitivityNumbers
import kotlin.math.roundToInt

/**
 * Deterministic spec-based Free Fire sensitivity calculator on the 0..200 scale.
 * All outputs are strictly starting points intended to be refined in Training Grounds.
 */
object SensitivityEngine {

    fun generate(
        device: DeviceSpec,
        ramGb: Int,
        playstyle: Playstyle
    ): GeneratedProfile {
        val ramFactor = when {
            ramGb <= 3 -> 16
            ramGb == 4 -> 11
            ramGb == 6 -> 6
            ramGb == 8 -> 2
            ramGb == 12 -> -2
            else -> -5 // 16GB - 24GB
        }

        val refreshFactor = when {
            device.refreshRateHz >= 144 -> -8
            device.refreshRateHz >= 120 -> -4
            device.refreshRateHz >= 90 -> 4
            else -> 12 // 60Hz
        }

        val touchFactor = when {
            device.touchSamplingHz >= 480 -> -8
            device.touchSamplingHz >= 300 -> -4
            device.touchSamplingHz >= 240 -> 0
            else -> 7
        }

        val screenFactor = ((6.6 - device.screenInches) * 8.0).roundToInt().coerceIn(-6, 12)
        val baseOffset = device.baseGeneralOffset.toInt()

        val styleDelta = when (playstyle) {
            Playstyle.BALANCED -> StyleDelta(0, 0, 0, 0, 0, 0)
            Playstyle.RUSHER -> StyleDelta(10, 12, 6, 4, -6, 14)
            Playstyle.ONE_TAP -> StyleDelta(16, 15, 8, 6, -4, 10)
            Playstyle.SNIPER -> StyleDelta(-6, -8, -10, -12, -16, -4)
        }

        val general = (162 + ramFactor + refreshFactor + touchFactor + screenFactor + baseOffset + styleDelta.general).coerceIn(85, 200)
        val redDot = (146 + ramFactor + refreshFactor + touchFactor + screenFactor + baseOffset + styleDelta.redDot).coerceIn(75, 200)
        val scope2x = (130 + (ramFactor / 2) + refreshFactor + (touchFactor / 2) + styleDelta.scope2x).coerceIn(65, 195)
        val scope4x = (114 + (ramFactor / 2) + refreshFactor + (touchFactor / 2) + styleDelta.scope4x).coerceIn(55, 185)
        val sniperScope = (78 + (refreshFactor / 2) + styleDelta.sniperScope).coerceIn(30, 140)
        val freeLook = (112 + (ramFactor / 2) + styleDelta.freeLook).coerceIn(50, 185)

        val tips = buildList {
            if (device.refreshRateHz >= 120) {
                add("${device.refreshRateHz}Hz display keeps camera panning fluid—if shots fly past the head, lower General by 5–8.")
            } else {
                add("${device.refreshRateHz}Hz display benefits from a slightly higher General baseline so quick drags feel crisp.")
            }
            if (device.touchSamplingHz >= 360) {
                add("High ${device.touchSamplingHz}Hz touch sampling reduces drag distance; keep Red Dot controlled before increasing further.")
            }
            if (ramGb <= 4) {
                add("With ${ramGb}GB RAM, use Smooth graphics + High FPS to prevent frame drops during close-range fights.")
            }
            when (playstyle) {
                Playstyle.ONE_TAP -> add("For One-Tap drags, test a 44–52% fire button size and practice rhythmic vertical pulls.")
                Playstyle.RUSHER -> add("Rusher presets boost close-range turning speed—fine-tune 2X Scope if sprays drift wide.")
                Playstyle.SNIPER -> add("Sniper Scope starts calmer for micro-adjustments; raise by +4 at a time if quick-scopes feel slow.")
                Playstyle.BALANCED -> add("Start here across 2–3 Training Grounds sessions, adjusting only 1 slider at a time.")
            }
        }

        val dpiHint = device.dpiHint.toInt() + when (playstyle) {
            Playstyle.ONE_TAP -> 40
            Playstyle.RUSHER -> 20
            Playstyle.BALANCED -> 0
            Playstyle.SNIPER -> -10
        }

        return GeneratedProfile(
            device = device,
            ramGb = ramGb,
            playstyle = playstyle,
            numbers = SensitivityNumbers(
                general = general,
                redDot = redDot,
                scope2x = scope2x,
                scope4x = scope4x,
                sniperScope = sniperScope,
                freeLook = freeLook
            ),
            tuningTips = tips,
            dpiSuggestion = dpiHint.coerceIn(360, 620)
        )
    }

    private data class StyleDelta(
        val general: Int,
        val redDot: Int,
        val scope2x: Int,
        val scope4x: Int,
        val sniperScope: Int,
        val freeLook: Int
    )
}
