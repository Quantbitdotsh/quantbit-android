package sh.quantbit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PrismLattice(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val pitch = 10.dp.toPx()
        val hairline = Color.Black
        var x = 0f
        while (x <= size.width) {
            drawLine(hairline, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.5f)
            x += pitch
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(hairline, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.5f)
            y += pitch
        }
    }
}
