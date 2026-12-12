package app.tailender.design

import kotlin.math.pow

/** WCAG 2 contrast ratio. A translucent [fg] is composited over [bg] first. */
fun contrastRatio(fg: Long, bg: Long): Double {
    val a = ((fg shr 24) and 0xFF) / 255.0
    fun ch(c: Long, shift: Int) = ((c shr shift) and 0xFF) / 255.0
    fun lum(r: Double, g: Double, b: Double): Double {
        fun lin(v: Double) = if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        return 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b)
    }
    val (br, bgG, bb) = Triple(ch(bg, 16), ch(bg, 8), ch(bg, 0))
    val l1 = lum(a * ch(fg, 16) + (1 - a) * br, a * ch(fg, 8) + (1 - a) * bgG, a * ch(fg, 0) + (1 - a) * bb)
    val l2 = lum(br, bgG, bb)
    return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
}
