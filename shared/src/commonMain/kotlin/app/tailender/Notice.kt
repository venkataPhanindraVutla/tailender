package app.tailender

import app.tailender.account.AuthFailure

/** Every message a screen can show. Android maps each to a string resource; [en] is the English source. */
enum class Msg(val en: String) {
    ENTER_FULL_EMAIL("Enter a full email address."),
    WRONG_CODE("That code didn't work. Check it or send a new one."),
    RATE_LIMITED("Too many tries. Wait a minute and send a new code."),
    NO_SIGNAL("No signal. Try again when you're back online."),
    SOMETHING_WRONG("Something went wrong. Try again."),
    ENTER_NAME("Enter your name."),
    ENTER_BIKE_NAME("Enter your bike's name."),
    ENTER_RANGE("Enter the range on a full tank, in km."),
    CLUB_NAME_LENGTH("Club names are 2 to 40 characters."),
    ALREADY_MEMBER("You're already in {club}."),
    ALREADY_PENDING("Your request is waiting for a lead."),
    CLUB_NOT_FOUND("No club with that code. Check it with your lead."),
    JOIN_REQUESTED("Request sent. A lead will let you in."),
    LAST_LEAD("Make someone else a lead first."),
}

data class Notice(val msg: Msg, val arg: String? = null) {
    val en: String get() = msg.en.replace("{club}", arg.orEmpty())
}

fun Throwable.notice(): Notice = Notice(
    when ((this as? AuthFailure)?.reason) {
        AuthFailure.Reason.WRONG_OR_EXPIRED_CODE -> Msg.WRONG_CODE
        AuthFailure.Reason.RATE_LIMITED -> Msg.RATE_LIMITED
        AuthFailure.Reason.NETWORK -> Msg.NO_SIGNAL
        else -> Msg.SOMETHING_WRONG
    },
)
