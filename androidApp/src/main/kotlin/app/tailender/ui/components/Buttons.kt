package app.tailender.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

enum class ButtonKind { PRIMARY, GHOST, SIGNAL }

private val ButtonShape = RoundedCornerShape(14.dp)

/** DESIGN-SPEC §5.1: 56 dp, radius 14, one PRIMARY per view. Compose skips the press animation when the system animator scale is 0. */
@Composable
fun TButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: ButtonKind = ButtonKind.PRIMARY, enabled: Boolean = true) {
    val p = T.palette
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, tween(90), label = "press")
    val (bg, fg) = when (kind) {
        ButtonKind.PRIMARY -> p.ink to p.onInk
        ButtonKind.GHOST -> p.surfaceRaised to p.text
        ButtonKind.SIGNAL -> p.signal to p.onSignal
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .alpha(if (enabled) 1f else 0.4f)
            .clip(ButtonShape)
            .background(bg.color)
            .then(if (kind == ButtonKind.GHOST) Modifier.border(1.dp, p.borderStrong.color, ButtonShape) else Modifier)
            .clickable(source, ripple(), enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.type.button, color = fg.color) }
}

/** A quiet text-only action ("Send a new code", "Delete account"). */
@Composable
fun TTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = T.palette.text.color, enabled: Boolean = true) {
    Box(
        modifier
            .heightIn(min = 44.dp)
            .clip(ButtonShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = T.type.row, color = if (enabled) color else T.palette.textMuted.color) }
}
