package com.alfred.shared.ui.settings

import com.alfred.shared.generated.resources.Res
import com.alfred.shared.generated.resources.app_icon_aurum_dark
import com.alfred.shared.generated.resources.app_icon_aurum_light
import com.alfred.shared.generated.resources.app_icon_christmas
import com.alfred.shared.generated.resources.app_icon_violet
import com.alfred.shared.generated.resources.app_icon_midnight
import com.alfred.shared.generated.resources.app_icon_emerald
import com.alfred.shared.generated.resources.app_icon_crimson
import com.alfred.shared.generated.resources.app_icon_founder_gold
import com.alfred.shared.generated.resources.app_icon_deep_teal
import com.alfred.shared.generated.resources.app_icon_electric_lime
import com.alfred.shared.generated.resources.app_icon_ember
import com.alfred.shared.generated.resources.app_icon_gradient_dark
import com.alfred.shared.generated.resources.app_icon_gradient_light
import com.alfred.shared.generated.resources.app_icon_grape
import com.alfred.shared.generated.resources.app_icon_haze_dark
import com.alfred.shared.generated.resources.app_icon_haze_light
import com.alfred.shared.generated.resources.app_icon_lavender
import com.alfred.shared.generated.resources.app_icon_leap_dark
import com.alfred.shared.generated.resources.app_icon_leap_light
import com.alfred.shared.generated.resources.app_icon_mallow
import com.alfred.shared.generated.resources.app_icon_midnight_blue
import com.alfred.shared.generated.resources.app_icon_neural_aero
import com.alfred.shared.generated.resources.app_icon_neural_synth
import com.alfred.shared.generated.resources.app_icon_original
import com.alfred.shared.generated.resources.app_icon_palestine
import com.alfred.shared.generated.resources.app_icon_palestine_flag
import com.alfred.shared.generated.resources.app_icon_palestine_keffiyeh_classic
import com.alfred.shared.generated.resources.app_icon_palestine_keffiyeh_gray
import com.alfred.shared.generated.resources.app_icon_palestine_keffiyeh_soft
import com.alfred.shared.generated.resources.app_icon_palestine_plain
import com.alfred.shared.generated.resources.app_icon_palestine_white
import com.alfred.shared.generated.resources.app_icon_pink_sass
import com.alfred.shared.generated.resources.app_icon_plus
import com.alfred.shared.generated.resources.app_icon_rainbow_aurora
import com.alfred.shared.generated.resources.app_icon_rainbow_spectrum
import com.alfred.shared.generated.resources.app_icon_static
import com.alfred.shared.generated.resources.app_icon_train_black
import com.alfred.shared.generated.resources.app_icon_train_white
import com.alfred.shared.generated.resources.app_icon_zenith_dark
import com.alfred.shared.generated.resources.app_icon_zenith_light
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZoneContext
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.StringResource
import kotlin.time.Clock

/** Launcher icons on Android and iOS. Names are saved as the preference value and match the iOS asset names. */
enum class AppIcon(
    val label: StringResource,
    val isPalestineVariant: Boolean = false,
) {
    ORIGINAL(Res.string.app_icon_original),
    VIOLET(Res.string.app_icon_violet),
    MIDNIGHT(Res.string.app_icon_midnight),
    EMERALD(Res.string.app_icon_emerald),
    CRIMSON(Res.string.app_icon_crimson),
    FOUNDER_GOLD(Res.string.app_icon_founder_gold),
    CHRISTMAS(Res.string.app_icon_christmas),
    PALESTINE(Res.string.app_icon_palestine),
    PALESTINE_KEFFIYEH_SOFT(Res.string.app_icon_palestine_keffiyeh_soft, isPalestineVariant = true),
    PALESTINE_KEFFIYEH_GRAY(Res.string.app_icon_palestine_keffiyeh_gray, isPalestineVariant = true),
    PALESTINE_KEFFIYEH_CLASSIC(Res.string.app_icon_palestine_keffiyeh_classic, isPalestineVariant = true),
    PALESTINE_PLAIN(Res.string.app_icon_palestine_plain, isPalestineVariant = true),
    PALESTINE_WHITE(Res.string.app_icon_palestine_white, isPalestineVariant = true),
    PALESTINE_FLAG(Res.string.app_icon_palestine_flag, isPalestineVariant = true),
    PLUS(Res.string.app_icon_plus),
    ZENITH_WHITE(Res.string.app_icon_zenith_dark),
    ZENITH_BLACK(Res.string.app_icon_zenith_light),
    PINK_SASS(Res.string.app_icon_pink_sass),
    MIDNIGHT_BLUE(Res.string.app_icon_midnight_blue),
    ELECTRIC_LIME(Res.string.app_icon_electric_lime),
    EMBER(Res.string.app_icon_ember),
    DEEP_TEAL(Res.string.app_icon_deep_teal),
    LAVENDER(Res.string.app_icon_lavender),
    GRAPE(Res.string.app_icon_grape),
    AURUM_DARK(Res.string.app_icon_aurum_dark),
    AURUM_LIGHT(Res.string.app_icon_aurum_light),
    HAZE_DARK(Res.string.app_icon_haze_dark),
    ARCTIC_HAZE(Res.string.app_icon_haze_light),
    LEAP_DARK(Res.string.app_icon_leap_dark),
    LAVENDER_LEAP(Res.string.app_icon_leap_light),
    MALLOW(Res.string.app_icon_mallow),
    NEURAL_AERO(Res.string.app_icon_neural_aero),
    NEURAL_SYNTH(Res.string.app_icon_neural_synth),
    PRIDE_SPECIAL(Res.string.app_icon_rainbow_aurora),
    PRIDE_SPECTRUM(Res.string.app_icon_rainbow_spectrum),
    STATIC(Res.string.app_icon_static),
    GRADIENT(Res.string.app_icon_gradient_dark),
    GRADIENT_LIGHT(Res.string.app_icon_gradient_light),
    TRAIN_BLACK(Res.string.app_icon_train_black),
    TRAIN_WHITE(Res.string.app_icon_train_white),
    ;

    /** Seasonal icons are only on offer for part of the year. Outside it, whoever picked one keeps it. */
    private fun isInSeason(date: LocalDate): Boolean =
        this != CHRISTMAS || date.month == Month.DECEMBER || (date.month == Month.JANUARY && date.day <= 7)

    companion object {
        /** Only these are offered. Older choices fall back to Original. */
        private val offered get() = listOf(ORIGINAL, VIOLET, MIDNIGHT, EMERALD, CRIMSON, FOUNDER_GOLD)

        fun fromPreference(value: String): AppIcon = offered.firstOrNull { it.name == value } ?: ORIGINAL

        /** The icons the picker offers. */
        fun available(
            regionRestricted: Boolean,
            selected: AppIcon,
        ): List<AppIcon> = offered
    }
}
