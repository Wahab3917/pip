package one.mindly.pip.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

import one.mindly.pip.R
import one.mindly.pip.ui.theme.PipMotion
import one.mindly.pip.ui.theme.PipSpacing

/**
 * The circle on the left of a thought: empty while the idea is live, filled Sprout with a tick once it is
 * done. The visible circle is small and calm; the tap area around it is the full [PipSpacing.checkHit].
 */
@Composable
fun CheckCircle(checked: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(if (checked) R.string.done_unmark else R.string.done_mark)
    val fill by animateColorAsState(if (checked) colors.primary else Color.Transparent, tween(PipMotion.SHORT_MS), label = "fill")
    val edge by animateColorAsState(
        if (checked) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.55f), tween(PipMotion.SHORT_MS), label = "edge",
    )
    Box(
        modifier
            .size(PipSpacing.checkHit)
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(PipSpacing.checkCircle)
                .clip(CircleShape)
                .background(fill)
                .border(1.5.dp, edge, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(PipSpacing.checkIcon))
            }
        }
    }
}
