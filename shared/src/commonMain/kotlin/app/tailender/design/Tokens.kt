package app.tailender.design

/** Semantic colour tokens as ARGB, copied from DESIGN-SPEC §3.1–3.3. Screens use these, never raw colours. */
data class Palette(
    val bg: Long, val surface: Long, val surfaceRaised: Long, val surfaceInset: Long,
    val surfaceHover: Long, val surfaceActive: Long,
    val border: Long, val borderStrong: Long, val borderFocus: Long,
    val text: Long, val textSecondary: Long, val textMuted: Long, val textSubtle: Long,
    val ink: Long, val onInk: Long,
    val signal: Long, val signalText: Long, val signalSoft: Long, val onSignal: Long,
    val success: Long, val successSoft: Long,
    val danger: Long, val dangerSoft: Long, val dangerFill: Long,
    val route: Long, val routeDone: Long,
)

object Tokens {
    val night = Palette(
        bg = 0xFF0B0C0E, surface = 0xFF141619, surfaceRaised = 0xFF1C1F23, surfaceInset = 0xFF0F1113,
        surfaceHover = 0xFF22262B, surfaceActive = 0xFF2B3036,
        border = 0x14FFFFFF, borderStrong = 0x2EFFFFFF, borderFocus = 0xFFFFB020,
        text = 0xFFF2F2EE, textSecondary = 0xFFC5C8CD, textMuted = 0xFF959AA1, textSubtle = 0xFF60656C,
        ink = 0xFFF2F2EE, onInk = 0xFF0B0C0E,
        signal = 0xFFFFB020, signalText = 0xFFFFC24D, signalSoft = 0x24FFB020, onSignal = 0xFF1A1203,
        success = 0xFF3DD9A0, successSoft = 0x243DD9A0,
        danger = 0xFFFF6159, dangerSoft = 0x21FF6159, dangerFill = 0xFFE5352B,
        route = 0x6BF2F2EE, routeDone = 0xFFF2F2EE,
    )

    // Day has no on-signal value in the spec; it keeps Night's #1A1203 on the same amber fill.
    val day = Palette(
        bg = 0xFFF2F1EC, surface = 0xFFFBFAF7, surfaceRaised = 0xFFFFFFFF, surfaceInset = 0xFFE8E6E0,
        surfaceHover = 0xFFECEAE4, surfaceActive = 0xFFE2DFD8,
        border = 0x1A101113, borderStrong = 0x38101113, borderFocus = 0xFFB87300,
        text = 0xFF101113, textSecondary = 0xFF383B40, textMuted = 0xFF5B5F66, textSubtle = 0xFF8D9097,
        ink = 0xFF101113, onInk = 0xFFFBFAF7,
        signal = 0xFFFFB020, signalText = 0xFF8A5600, signalSoft = 0x29E89A00, onSignal = 0xFF1A1203,
        success = 0xFF0B7F57, successSoft = 0x1F0B7F57,
        danger = 0xFFC8261C, dangerSoft = 0x1AC8261C, dangerFill = 0xFFD92D20,
        route = 0x57101113, routeDone = 0xFF101113,
    )

    /** r1–r8; initials on them are [riderInitials]. */
    val riderColours = listOf(0xFF5AA9FF, 0xFFFF8A66, 0xFF3DD9A0, 0xFFB98CFF, 0xFFFF7AB8, 0xFF4FD6E8, 0xFFB8E05A, 0xFFE8C39E)
    const val riderInitials = 0xFF0B0C0E
}
