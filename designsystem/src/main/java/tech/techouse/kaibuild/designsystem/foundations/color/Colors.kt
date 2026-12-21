package tech.techouse.kaibuild.designsystem.foundations.color



import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Semantic colors exposed by the current KaiBuild theme.
 *
 * Screens should consume these roles rather than raw palette values.
 */
@Immutable
data class KaiBuildColors(
    val text: TextColors,
    val background: BackgroundColors,
    val border: BorderColors,
    val icon: IconColors,
    val status: StatusColors,
    val static: StaticColors,
    val action: ActionColors,
    val gradiant: GradiantColors,
    val textField: TextFieldColors,
    val media: MediaColors,
)

/**
 * Text roles.
 */
@Immutable
data class TextColors(
    val primary: Color,
    val heading: Color,
    val body: Color,
    val secondary: Color,
    val muted: Color,
    val placeholder: Color,
    val disabled: Color,
)

/**
 * General application surfaces.
 */
@Immutable
data class BackgroundColors(
    val canvas: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val elevated: Color,
    val card: Color,
)

/**
 * Borders and separators.
 */
@Immutable
data class BorderColors(
    val default: Color,
    val subtle: Color,
    val strong: Color,
    val focus: Color,
)

/**
 * Icon roles.
 */
@Immutable
data class IconColors(
    val primary: Color,
    val secondary: Color,
    val muted: Color,
    val inactive: Color,
)

/**
 * A semantic status color and its foreground/container variants.
 */
@Immutable
data class StatusRole(
    val main: Color,
    val onMain: Color,
    val container: Color,
    val onContainer: Color,
)

/**
 * Application status colors.
 *
 * Error represents semantic errors.
 * It is intentionally separate from the brand red accent.
 */
@Immutable
data class StatusColors(
    val success: StatusRole,
    val warning: StatusRole,
    val info: StatusRole,
    val error: StatusRole,
)

/**
 * Colors that remain visually constant across light and dark themes.
 */
@Immutable
data class StaticColors(
    val white: Color,
    val black: Color,
    val transparent: Color,
)

/**
 * Interactive action states.
 */
@Immutable
data class ActionColors(
    val primaryHover: Color,
    val primaryPressed: Color,
)

/**
 * Hero banners and promotional sections.
 */
@Immutable
data class GradiantColors(
    val gradientStart: Color,
    val gradientEnd: Color,
    val chipBorder: Color,
)

/**
 * Text field component colors.
 */
@Immutable
data class TextFieldColors(
    val container: Color,
    val disabledContainer: Color,
)

/**
 * Video player and media overlay colors.
 *
 * These colors are designed for use over media content,
 * rather than ordinary application surfaces.
 */
@Immutable
data class MediaColors(
    val onMedia: Color,
    val onMediaMuted: Color,
    val scrim: Color,
    val glass: Color,
    val glassBorder: Color,
    val glassChip: Color,
    val indicatorInactive: Color,
    val buttonContainer: Color,
)
