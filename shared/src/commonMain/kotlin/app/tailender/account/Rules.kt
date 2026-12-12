package app.tailender.account

private val EMAIL = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
private val CODE = Regex("^[0-9]{6}$")

fun normaliseEmail(raw: String): String = raw.trim().lowercase()

fun isValidEmail(email: String): Boolean = EMAIL.matches(email)

fun isValidCode(code: String): Boolean = CODE.matches(code)

/** "+919876543210" → "+91 ••••• 43210": the country code and the last five digits. */
fun maskPhone(phone: String?): String? {
    if (phone == null) return null
    val digits = phone.filter { it.isDigit() }
    if (digits.length <= 5) return "•••••"
    val country = if (digits.length > 10) "+" + digits.dropLast(10) + " " else ""
    return country + "••••• " + digits.takeLast(5)
}

fun normaliseClubCode(raw: String): String = raw.filterNot { it.isWhitespace() || it == '-' }.uppercase()
