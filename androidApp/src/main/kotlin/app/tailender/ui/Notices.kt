package app.tailender.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.tailender.Msg
import app.tailender.Notice
import app.tailender.R

@Composable
fun Notice.text(): String = stringResource(
    when (msg) {
        Msg.ENTER_FULL_EMAIL -> R.string.msg_enter_full_email
        Msg.WRONG_CODE -> R.string.msg_wrong_code
        Msg.RATE_LIMITED -> R.string.msg_rate_limited
        Msg.NO_SIGNAL -> R.string.msg_no_signal
        Msg.SOMETHING_WRONG -> R.string.msg_something_wrong
        Msg.ENTER_NAME -> R.string.msg_enter_name
        Msg.ENTER_BIKE_NAME -> R.string.msg_enter_bike_name
        Msg.ENTER_RANGE -> R.string.msg_enter_range
        Msg.CLUB_NAME_LENGTH -> R.string.msg_club_name_length
        Msg.ALREADY_MEMBER -> R.string.msg_already_member
        Msg.ALREADY_PENDING -> R.string.msg_already_pending
        Msg.CLUB_NOT_FOUND -> R.string.msg_club_not_found
        Msg.JOIN_REQUESTED -> R.string.msg_join_requested
        Msg.LAST_LEAD -> R.string.msg_last_lead
    },
    arg.orEmpty(),
)
