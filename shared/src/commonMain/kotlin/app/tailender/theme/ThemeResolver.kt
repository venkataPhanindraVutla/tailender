package app.tailender.theme

enum class ThemeSetting { AUTOMATIC, DAY, NIGHT }

enum class Theme { DAY, NIGHT }

private val FALLBACK = SunTimes(6 * 60, 18 * 60 + 30)

/** Automatic follows sunrise and sunset; without a location it treats 06:00–18:30 as day. */
fun resolveTheme(setting: ThemeSetting, minutesNow: Int, sun: SunTimes?): Theme = when (setting) {
    ThemeSetting.DAY -> Theme.DAY
    ThemeSetting.NIGHT -> Theme.NIGHT
    ThemeSetting.AUTOMATIC -> {
        val s = sun ?: FALLBACK
        if (minutesNow >= s.sunriseMinutes && minutesNow < s.sunsetMinutes) Theme.DAY else Theme.NIGHT
    }
}
