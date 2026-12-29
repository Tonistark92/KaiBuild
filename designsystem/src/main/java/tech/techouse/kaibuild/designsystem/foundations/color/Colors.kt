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
    val navigation: NavigationColors,
    val gradiant: GradiantColors,
    val textField: TextFieldColors,
    val media: MediaColors,
    val indicator: IndicatorColors,
    val chart: ChartColors,
    val heatMap: HeatMapColors,
    val logo: LogoColors,
    val shadow: ShadowColors,
    val motion: MotionColors,
    val illustration: IllustrationColors,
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
    val link: Color,             // new: links and selected chip labels
)


@Immutable
data class IndicatorColors(
    val active: Color,
    val inactive: Color,
)
/**
 * General application surfaces.
 */
@Immutable
data class BackgroundColors(
    val canvas: Color,
    val screen: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val elevated: Color,
    val card: Color,
    val scrim: Color,            // new: behind bottom sheets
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
    val unFocus: Color,
    val divider: Color,          // new: card outlines and row separators
    val control: Color,          // new: text fields and outlined buttons
    val selected: Color,         // new: selected chip and focus ring
    val unchecked: Color,        // new: empty radio button and checkbox
    val handle: Color,           // new: bottom sheet handle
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
    val active: Color,
    val success: Color,          // new
    val brand: Color,            // new
    val systemBar: Color,        // new: time, signal and battery
)

/**
 * A semantic status color and its foreground/container variants.
 */
@Immutable
data class StatusRole(
    val main: Color,
    val onMain: Color,
    val container: Color,        // soft: cards, chips
    val onContainer: Color,
    val containerStrong: Color,  // stronger: alerts, OTP error field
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
    val loading: StatusRole,
    val neutral: StatusRole,     // new: "insufficient data"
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
    val primary: Color,          // new
    val onPrimary: Color,        // new
    val primaryHover: Color,
    val primaryPressed: Color,
    val disabledContainer: Color,  // new
    val onDisabled: Color,         // new
)

/**
 * main banners and promotional sections.
 */
@Immutable
data class GradiantColors(
    val gradientStart: Color,
    val gradientEnd: Color,
    val surfaceBorder: Color,
)

@Immutable
data class NavigationColors(
    val selectedContainer: Color,
    val selectedIcon: Color,
    val selectedLabel: Color,
    val unselectedIcon: Color,
    val unselectedLabel: Color,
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
    val onGlass: Color,
    val glassBorder: Color,
    val glassChip: Color,
    val indicatorInactive: Color,
    val indicatorActive: Color,
    val buttonContainer: Color,
)

/**
 * Chart colors used by bars, lines, gauges and timelines.
 *
 * Use status roles for text and badges, and these roles for the drawn shapes.
 */
@Immutable
data class ChartColors(
    val actual: Color,           // work built, main series
    val plan: Color,             // dashed plan line
    val planBar: Color,          // plan to date, behind the actual bar
    val critical: Color,         // late, behind plan
    val warning: Color,          // close to plan, at risk
    val good: Color,             // on plan, on time
    val benchmark: Color,        // average, previous period, contract value
    val neutral: Color,          // series that needs no attention
    val track: Color,            // empty part of rings and gauges
    val axis: Color,             // baseline and timeline line
    val gap: Color,              // area between plan and actual
    val gapCritical: Color,      // same area when the project is critical
    val periodBand: Color,       // selected period behind the line chart
)

/**
 * Heat map and shaded table cells.
 */
@Immutable
data class HeatMapColors(
    val actNow: Color,
    val onActNow: Color,
    val actSoon: Color,
    val watch: Color,
    val clear: Color,
    val empty: Color,
    val onCell: Color,           // text on every cell except actNow
    val onEmpty: Color,
    val selectedBorder: Color,
    val shadeHigh: Color,        // comparison table, worst values
    val shadeMedium: Color,
    val shadeLow: Color,
    val shadeNone: Color,
)

/**
 * Logo colors.
 */
@Immutable
data class LogoColors(
    val kaidocTeal: Color,
    val kaidocBlue: Color,
    val kaitechTeal: Color,
    val kaitechBlue: Color,
)

/**
 * Shadow colors, from the lightest to the strongest elevation.
 */
@Immutable
data class ShadowColors(
    val card: Color,
    val raised: Color,
    val icon: Color,
    val dialog: Color,
    val brand: Color,            // under the round brand button
)

/**
 * Colors that appear only while something is animating.
 */
@Immutable
data class MotionColors(
    val highlight: Color,        // row that has just changed
    val completed: Color,        // finished item before it leaves the list
    val buttonPulse: Color,
    val haloPulse: Color,
    val stepPulse: Color,
    val stepActive: Color,
    val stepResting: Color,
    val shine: Color,
    val shineSoft: Color,
    val loader: Color,
    val loaderTrack: Color,
)

/**
 * Onboarding pictures and the worker figure.
 */
@Immutable
data class IllustrationColors(
    val tealContainer: Color,
    val teal: Color,
    val tealSoft: Color,
    val infoContainer: Color,
    val info: Color,
    val blue: Color,
    val success: Color,
    val warning: Color,
    val skin: Color,
    val paperStart: Color,
    val paperEnd: Color,
)