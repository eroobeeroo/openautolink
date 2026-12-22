package com.openautolink.app.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.openautolink.app.R
import com.openautolink.app.data.AppPreferences

@Composable
internal fun FloatingOalButtonSetting(
    selectedShape: String,
    onShapeSelected: (String) -> Unit,
    autoHide: Boolean = false,
    onAutoHideChange: ((Boolean) -> Unit)? = null,
) {
    Column(Modifier.fillMaxWidth().selectableGroup()) {
        SectionHeader("Floating OAL button")
        SettingsHelp(
            "Changes the draggable OpenAutoLink button over Android Auto and CarPlay. " +
                "Applies immediately without reconnecting.",
        )
        FloatingOalShapeOption(
            value = AppPreferences.OVERLAY_BUTTON_SHAPE_ROUND,
            label = "Round · Android Auto",
            description = "A circular floating button that matches Android Auto's style.",
            selected = selectedShape == AppPreferences.OVERLAY_BUTTON_SHAPE_ROUND,
            onClick = { onShapeSelected(AppPreferences.OVERLAY_BUTTON_SHAPE_ROUND) },
        )
        FloatingOalShapeOption(
            value = AppPreferences.OVERLAY_BUTTON_SHAPE_ROUNDED_SQUARE,
            label = "Rounded square · CarPlay",
            description = "A rounded-square floating button that matches CarPlay's style.",
            selected = selectedShape == AppPreferences.OVERLAY_BUTTON_SHAPE_ROUNDED_SQUARE,
            onClick = { onShapeSelected(AppPreferences.OVERLAY_BUTTON_SHAPE_ROUNDED_SQUARE) },
        )
    }
    if (onAutoHideChange != null) SettingsToggleRow(
        label = "Hide during CarPlay",
        checked = autoHide,
        onCheckedChange = onAutoHideChange,
        controlModifier = Modifier.testTag("overlayButtonAutoHide"),
    ) {
        Text("Hide during CarPlay", style = MaterialTheme.typography.bodyLarge)
        Text("Hides the button 10 seconds after CarPlay appears. To open OAL controls, hold three fingers " +
            "on the CarPlay screen for about a second. The button stays visible when CarPlay is not showing.",
            style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun FloatingOalShapeOption(
    value: String,
    label: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp)
            .testTag("overlayButtonShape_$value"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(12.dp))
        Image(
            painter = painterResource(R.mipmap.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(48.dp).clip(
                if (value == AppPreferences.OVERLAY_BUTTON_SHAPE_ROUND) CircleShape
                else RoundedCornerShape(12.dp),
            ),
            contentScale = ContentScale.Crop,
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
            Text(description, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
