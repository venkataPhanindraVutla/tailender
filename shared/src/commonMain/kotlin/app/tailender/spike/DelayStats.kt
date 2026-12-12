package app.tailender.spike

fun medianDelayMs(delays: List<Long>): Long? {
    if (delays.isEmpty()) return null
    val s = delays.sorted()
    val mid = s.size / 2
    return if (s.size % 2 == 1) s[mid] else (s[mid - 1] + s[mid]) / 2
}
