package tech.techouse.kaibuild.designsystem.components.animation.charts

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDefaults
import tech.techouse.kaibuild.designsystem.components.adaptive.ChartDimens
import tech.techouse.kaibuild.designsystem.theme.KaiBuildTheme

@Composable
fun MonthTable(
    columns: List<String>,
    rows: List<HeatRow>,
    modifier: Modifier = Modifier,
    dimens: ChartDimens = ChartDefaults.dimens(),
    restartKey: Int = 0,
    onCellClick: (row: Int, column: Int) -> Unit = { _, _ -> },
) {
    HeatmapTable(
        columns = columns,
        rows = rows,
        modifier = modifier,
//        dimens = dimens,
        showRowArrow = false,
        restartKey = restartKey,
        onCellClick = onCellClick,
    )
}

private fun previewRow(
    name: String,
    vararg cells: Pair<String, HeatLevel>,
): HeatRow = HeatRow(
    name = name,
    cells = cells.map { (text, level) ->
        HeatCell(text, level)
    },
)

@Preview(
    name = "Month Table - Phone",
    showBackground = true,
    widthDp = 393,
)
@Preview(
    name = "Month Table - Landscape",
    showBackground = true,
    widthDp = 852,
    heightDp = 393,
)
@Composable
private fun MonthTablePreview() {
    KaiBuildTheme {
        MonthTable(
            columns = listOf("Jan", "Feb", "Mar", "Apr"),
            rows = listOf(
                previewRow(
                    "Design",
                    "85%" to HeatLevel.Good,
                    "72%" to HeatLevel.Good,
                    "60%" to HeatLevel.Warning,
                    "45%" to HeatLevel.Bad,
                ),
                previewRow(
                    "Development",
                    "90%" to HeatLevel.Good,
                    "80%" to HeatLevel.Good,
                    "55%" to HeatLevel.Warning,
                    "35%" to HeatLevel.Bad,
                ),
                previewRow(
                    "Testing",
                    "95%" to HeatLevel.Good,
                    "65%" to HeatLevel.Warning,
                    "40%" to HeatLevel.Bad,
                    "20%" to HeatLevel.ActNow,
                ),
            ),
        )
    }
}


/** The heatmap without row arrows, so both tables size and animate the same way. */
//@Composable
//fun MonthTable(
//    columns: List<String>,
//    rows: List<HeatRow>,
//    modifier: Modifier = Modifier,
//    restartKey: Int = 0,
//    onCellClick: (row: Int, column: Int) -> Unit = { _, _ -> },
//) = HeatmapTable(
//    columns = columns,
//    rows = rows,
//    modifier = modifier,
//    showRowArrow = false,
//    restartKey = restartKey,
//    onCellClick = onCellClick,
//)
//
//private fun previewRow(name: String, vararg cells: Pair<String, HeatLevel>) =
//    HeatRow(name, cells.map { (text, level) -> HeatCell(text, level) })
//
//@Preview(name = "Phone", showBackground = true, widthDp = 393)
//@Preview(name = "Landscape", showBackground = true, widthDp = 852, heightDp = 393)
//@Composable
//private fun MonthTablePreview() {
//    KaiBuildTheme {
//        MonthTable(
//            columns = listOf("Jan", "Feb", "Mar", "Apr"),
//            rows = listOf(
//                previewRow(
//                    "Design", "85%" to HeatLevel.Good, "72%" to HeatLevel.Good,
//                    "60%" to HeatLevel.Warning, "45%" to HeatLevel.Bad
//                ),
//                previewRow(
//                    "Development", "90%" to HeatLevel.Good, "80%" to HeatLevel.Good,
//                    "55%" to HeatLevel.Warning, "35%" to HeatLevel.Bad
//                ),
//                previewRow(
//                    "Testing", "95%" to HeatLevel.Good, "65%" to HeatLevel.Warning,
//                    "40%" to HeatLevel.Bad, "20%" to HeatLevel.ActNow
//                ),
//            ),
//        )
//    }
//}