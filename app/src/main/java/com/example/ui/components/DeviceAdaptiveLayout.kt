package com.example.ui.components

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TabletAndroid
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

enum class DeviceFormFactor {
    PHONE,
    TABLET,
    DESKTOP_PC,
    SMART_TV
}

data class AdaptiveDeviceMetrics(
    val formFactor: DeviceFormFactor,
    val feedColumns: Int,
    val maxContentWidth: Dp,
    val horizontalPadding: Dp,
    val useNavigationRail: Boolean
)

@Composable
fun rememberAdaptiveDeviceMetrics(
    availableWidth: Dp,
    availableHeight: Dp
): AdaptiveDeviceMetrics {
    val context = LocalContext.current
    return remember(context, availableWidth, availableHeight) {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val currentModeType = uiModeManager?.currentModeType ?: Configuration.UI_MODE_TYPE_NORMAL
        val isTvMode = currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        val isDeskMode = currentModeType == Configuration.UI_MODE_TYPE_DESK
        val hasTouchscreen = context.packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
        val isLandscape = availableWidth > availableHeight

        val formFactor = when {
            isTvMode || (!hasTouchscreen && availableWidth >= 840.dp && isLandscape) -> DeviceFormFactor.SMART_TV
            isDeskMode || availableWidth >= 1024.dp -> DeviceFormFactor.DESKTOP_PC
            availableWidth >= 600.dp -> DeviceFormFactor.TABLET
            else -> DeviceFormFactor.PHONE
        }

        when (formFactor) {
            DeviceFormFactor.SMART_TV -> AdaptiveDeviceMetrics(
                formFactor = DeviceFormFactor.SMART_TV,
                feedColumns = if (availableWidth >= 1120.dp) 3 else 2,
                maxContentWidth = 1440.dp,
                horizontalPadding = 28.dp,
                useNavigationRail = true
            )
            DeviceFormFactor.DESKTOP_PC -> AdaptiveDeviceMetrics(
                formFactor = DeviceFormFactor.DESKTOP_PC,
                feedColumns = if (availableWidth >= 1120.dp) 3 else 2,
                maxContentWidth = 1320.dp,
                horizontalPadding = 24.dp,
                useNavigationRail = true
            )
            DeviceFormFactor.TABLET -> AdaptiveDeviceMetrics(
                formFactor = DeviceFormFactor.TABLET,
                feedColumns = if (availableWidth >= 720.dp) 2 else 1,
                maxContentWidth = 960.dp,
                horizontalPadding = 20.dp,
                useNavigationRail = availableWidth >= 720.dp
            )
            DeviceFormFactor.PHONE -> AdaptiveDeviceMetrics(
                formFactor = DeviceFormFactor.PHONE,
                feedColumns = 1,
                maxContentWidth = 760.dp,
                horizontalPadding = 16.dp,
                useNavigationRail = false
            )
        }
    }
}

fun Modifier.adaptiveFocusHighlight(
    accentColor: Color = CoralPrimary,
    cornerRadius: Dp = 20.dp
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.02f else if (isHovered) 1.01f else 1f,
        animationSpec = spring(),
        label = "adaptive_focus_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
        .hoverable(interactionSource = interactionSource)
        .focusable(interactionSource = interactionSource)
        .then(
            if (isFocused) {
                Modifier.border(
                    width = 2.5.dp,
                    color = accentColor,
                    shape = RoundedCornerShape(cornerRadius)
                )
            } else if (isHovered) {
                Modifier.border(
                    width = 1.5.dp,
                    color = accentColor.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(cornerRadius)
                )
            } else {
                Modifier
            }
        )
}

@Composable
fun DeviceFormFactorBadge(
    metrics: AdaptiveDeviceMetrics,
    language: PortalLanguage,
    modifier: Modifier = Modifier
) {
    val (icon, label, accent) = when (metrics.formFactor) {
        DeviceFormFactor.SMART_TV -> Triple(
            Icons.Rounded.Tv,
            PortalText.tr(language, "Smart TV режим", "Smart TV-Modus", "Smart TV Mode", "מצב Smart TV", "Mode Smart TV", "Режим Smart TV"),
            CoralPrimary
        )
        DeviceFormFactor.DESKTOP_PC -> Triple(
            Icons.Rounded.Computer,
            PortalText.tr(language, "ПК / Десктоп", "PC / Desktop", "PC / Desktop", "מחשב / שולחן עבודה", "PC / Bureau", "ПК / Десктоп"),
            EmeraldSecondary
        )
        DeviceFormFactor.TABLET -> Triple(
            Icons.Rounded.TabletAndroid,
            PortalText.tr(language, "Планшет", "Tablet", "Tablet", "טאבלט", "Tablette", "Планшет"),
            EmeraldSecondary
        )
        DeviceFormFactor.PHONE -> Triple(
            Icons.Rounded.PhoneAndroid,
            PortalText.tr(language, "Мобільний", "Mobil", "Mobile", "נייד", "Mobile", "Мобильный"),
            MaterialTheme.colorScheme.primary
        )
    }

    Surface(
        modifier = modifier.testTag("device_form_factor_badge"),
        shape = RoundedCornerShape(99.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}
