package io.github.scorebook

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RectangleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor as M3LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults as MiuixProgressDefaults
import top.yukonga.miuix.kmp.theme.Colors as MiuixColors
import top.yukonga.miuix.kmp.theme.LocalContentColor as MiuixLocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

/**
 * The two interface styles Scorebook can render with. Material3 is the default;
 * MiuiX is the Xiaomi HyperOS-style component library. Both are loaded at the same
 * time and every screen adapts to the selected style through the wrappers below.
 */
enum class UiStyle { Material, Miuix }

val LocalUiStyle = staticCompositionLocalOf { UiStyle.Material }

fun uiStyleOf(value: String): UiStyle = if (value == "miuix") UiStyle.Miuix else UiStyle.Material

/** MiuiX color scheme derived from Scorebook's accent palette (no Monet dynamic color). */
fun miuixColorsFrom(accent: String, dark: Boolean): MiuixColors {
    val s = ACCENT_SPECS[accent] ?: ACCENT_SPECS["purple"]!!
    return if (dark) miuixDarkColorScheme(
        primary = Color(s.dp),
        onPrimary = Color(0xFF381E72),
        primaryVariant = Color(s.dp),
        onPrimaryVariant = Color(s.lc),
        primaryContainer = Color(s.dc),
        onPrimaryContainer = Color(s.doc),
        disabledPrimary = Color(s.dp).copy(alpha = 0.38f),
        disabledOnPrimary = Color(0xFF381E72).copy(alpha = 0.5f),
        disabledPrimaryButton = Color(s.dp).copy(alpha = 0.38f),
        disabledPrimarySlider = Color(s.dp).copy(alpha = 0.5f),
        tertiaryContainer = Color(s.dc).copy(alpha = 0.25f),
        onTertiaryContainer = Color(s.dp)
    ) else miuixLightColorScheme(
        primary = Color(s.lp),
        onPrimary = Color.White,
        primaryVariant = Color(s.lp),
        onPrimaryVariant = Color(s.lc),
        primaryContainer = Color(s.lc),
        onPrimaryContainer = Color(s.loc),
        disabledPrimary = Color(s.lp).copy(alpha = 0.38f),
        disabledOnPrimary = Color.White,
        disabledPrimaryButton = Color(s.lp).copy(alpha = 0.38f),
        disabledPrimarySlider = Color(s.lp).copy(alpha = 0.5f),
        tertiaryContainer = Color(s.lc),
        onTertiaryContainer = Color(s.lp)
    )
}

/** Material3 color scheme mirroring a MiuiX palette, so the screens share one color vocabulary. */
fun m3SchemeFromMiuix(c: MiuixColors, dark: Boolean): ColorScheme {
    return if (dark) darkColorScheme(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primaryContainer, onPrimaryContainer = c.onPrimaryContainer,
        secondary = c.secondary, onSecondary = c.onSecondary,
        secondaryContainer = c.secondaryContainer, onSecondaryContainer = c.onSecondaryContainer,
        tertiary = c.primary, onTertiary = c.onPrimary,
        tertiaryContainer = c.tertiaryContainer, onTertiaryContainer = c.onTertiaryContainer,
        background = c.surface, onBackground = c.onBackground,
        surface = c.surface, onSurface = c.onSurface,
        surfaceVariant = c.surfaceVariant, onSurfaceVariant = c.onSurfaceVariantSummary,
        error = c.error, onError = c.onError,
        errorContainer = c.errorContainer, onErrorContainer = c.onErrorContainer,
        outline = c.outline, outlineVariant = c.dividerLine,
        surfaceContainerLow = c.surfaceContainer, surfaceContainer = c.surfaceContainer,
        surfaceContainerHigh = c.surfaceContainerHigh, surfaceContainerHighest = c.surfaceContainerHighest
    ) else lightColorScheme(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primaryContainer, onPrimaryContainer = c.onPrimaryContainer,
        secondary = c.secondary, onSecondary = c.onSecondary,
        secondaryContainer = c.secondaryContainer, onSecondaryContainer = c.onSecondaryContainer,
        tertiary = c.primary, onTertiary = c.onPrimary,
        tertiaryContainer = c.tertiaryContainer, onTertiaryContainer = c.onTertiaryContainer,
        background = c.surface, onBackground = c.onBackground,
        surface = c.surface, onSurface = c.onSurface,
        surfaceVariant = c.surfaceVariant, onSurfaceVariant = c.onSurfaceVariantSummary,
        error = c.error, onError = c.onError,
        errorContainer = c.errorContainer, onErrorContainer = c.onErrorContainer,
        outline = c.outline, outlineVariant = c.dividerLine,
        surfaceContainerLow = c.surfaceContainer, surfaceContainer = c.surfaceContainer,
        surfaceContainerHigh = c.surfaceContainerHigh, surfaceContainerHighest = c.surfaceContainerHighest
    )
}

@Composable
fun sbColorScheme(accent: String, dark: Boolean, style: UiStyle): ColorScheme =
    if (style == UiStyle.Miuix) m3SchemeFromMiuix(miuixColorsFrom(accent, dark), dark) else schemeFor(accent, dark)

// ---------------------------------------------------------------------------
// Same-name wrappers so call sites stay untouched while rendering either library.
// ---------------------------------------------------------------------------

@Composable
fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    style: TextStyle = TextStyle.Default
) {
    val resolved = if (style == TextStyle.Default) LocalTextStyle.current else style
    if (LocalUiStyle.current == UiStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.Text(
            text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
            fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
            textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
            overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
            style = resolved
        )
    } else {
        androidx.compose.material3.Text(
            text = text, modifier = modifier, color = color, fontSize = fontSize, fontStyle = fontStyle,
            fontWeight = fontWeight, fontFamily = fontFamily, letterSpacing = letterSpacing,
            textDecoration = textDecoration, textAlign = textAlign, lineHeight = lineHeight,
            overflow = overflow, softWrap = softWrap, maxLines = maxLines, minLines = minLines,
            style = resolved
        )
    }
}

@Composable
fun Icon(imageVector: ImageVector, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = Color.Unspecified) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = if (tint == Color.Unspecified) MiuixLocalContentColor.current else tint
        )
    } else {
        androidx.compose.material3.Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = if (tint == Color.Unspecified) M3LocalContentColor.current else tint
        )
    }
}

@Composable
fun IconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.IconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    } else {
        androidx.compose.material3.IconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val bg = if (color == Color.Unspecified) cs.surface else color
    val auto = contentColorFor(bg)
    val fg = when {
        contentColor != Color.Unspecified -> contentColor
        auto != Color.Unspecified -> auto
        else -> cs.onBackground
    }
    if (LocalUiStyle.current == UiStyle.Miuix) {
        CompositionLocalProvider(M3LocalContentColor provides fg) {
            top.yukonga.miuix.kmp.basic.Surface(
                modifier = modifier, shape = shape, color = bg, contentColor = fg,
                border = border, shadowElevation = shadowElevation, content = content
            )
        }
    } else {
        androidx.compose.material3.Surface(
            modifier = modifier, shape = shape, color = bg, contentColor = fg,
            tonalElevation = tonalElevation, shadowElevation = shadowElevation, border = border,
            content = {
                CompositionLocalProvider(MiuixLocalContentColor provides fg) { content() }
            }
        )
    }
}

@Composable
fun Switch(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled)
    } else {
        androidx.compose.material3.Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled)
    }
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val cs = MiuixTheme.colorScheme
        CompositionLocalProvider(
            M3LocalContentColor provides cs.primary,
            MiuixLocalContentColor provides cs.primary,
            LocalTextStyle provides MaterialTheme.typography.labelLarge
        ) {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                    .heightIn(min = 40.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    } else {
        androidx.compose.material3.TextButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val cs = MiuixTheme.colorScheme
        val typo = MaterialTheme.typography
        top.yukonga.miuix.kmp.overlay.OverlayDialog(
            show = true,
            onDismissRequest = onDismissRequest
        ) {
            CompositionLocalProvider(
                M3LocalContentColor provides cs.onSurface,
                MiuixLocalContentColor provides cs.onSurface
            ) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                    if (title != null) {
                        CompositionLocalProvider(LocalTextStyle provides typo.titleLarge.copy(color = cs.onSurface)) { title() }
                    }
                    if (text != null) {
                        Column(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                            CompositionLocalProvider(LocalTextStyle provides typo.bodyMedium.copy(color = cs.onSurfaceVariantSummary)) { text() }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 20.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dismissButton != null) { dismissButton(); }
                        confirmButton()
                    }
                }
            }
        }
    } else {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton,
            title = title,
            text = text
        )
    }
}

@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        val cs = MiuixTheme.colorScheme
        top.yukonga.miuix.kmp.basic.LinearProgressIndicator(
            progress = progress,
            modifier = modifier,
            colors = MiuixProgressDefaults.progressIndicatorColors(
                foregroundColor = if (color == Color.Unspecified) cs.primary else color,
                backgroundColor = if (trackColor == Color.Unspecified) cs.secondaryContainer else trackColor
            ),
            height = 8.dp
        )
    } else {
        val cs = MaterialTheme.colorScheme
        androidx.compose.material3.LinearProgressIndicator(
            progress = progress,
            modifier = modifier,
            color = if (color == Color.Unspecified) cs.primary else color,
            trackColor = if (trackColor == Color.Unspecified) cs.surfaceVariant else trackColor
        )
    }
}

@Composable
fun CircularProgressIndicator(modifier: Modifier = Modifier, strokeWidth: Dp = 4.dp) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.CircularProgressIndicator(
            modifier = modifier,
            progress = null,
            strokeWidth = strokeWidth,
            size = 18.dp
        )
    } else {
        androidx.compose.material3.CircularProgressIndicator(modifier = modifier, strokeWidth = strokeWidth)
    }
}

/** Root scaffold: Material3 Scaffold or MiuiX Scaffold (the latter hosts MiuiX popups/dialogs). */
@Composable
fun RootScaffold(
    containerColor: Color,
    bottomBar: @Composable () -> Unit,
    floatingActionButton: @Composable () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    if (LocalUiStyle.current == UiStyle.Miuix) {
        top.yukonga.miuix.kmp.basic.Scaffold(
            containerColor = containerColor,
            bottomBar = bottomBar,
            floatingActionButton = floatingActionButton,
            content = content
        )
    } else {
        androidx.compose.material3.Scaffold(
            containerColor = containerColor,
            bottomBar = bottomBar,
            floatingActionButton = floatingActionButton,
            content = content
        )
    }
}
