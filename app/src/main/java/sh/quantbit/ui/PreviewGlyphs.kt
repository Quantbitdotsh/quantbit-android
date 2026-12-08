package sh.quantbit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun OfflineGlyph() {
    Canvas(modifier = Modifier.size(18.dp, 14.dp)) {
        val stroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Square)
        drawArc(
            color = Ink50,
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(2f, 3f),
            size = androidx.compose.ui.geometry.Size(size.width - 4f, size.height),
            style = stroke,
        )
        drawArc(
            color = Ink50,
            startAngle = 215f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(5f, 7f),
            size = androidx.compose.ui.geometry.Size(size.width - 10f, size.height - 6f),
            style = stroke,
        )
        drawLine(Ink50, Offset(3f, size.height - 1f), Offset(size.width - 2f, 1f), strokeWidth = 1.dp.toPx())
    }
}

@Composable
fun SendGlyph() {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Square)
        val path = Path().apply {
            moveTo(size.width / 2, size.height - 2f)
            lineTo(size.width / 2, 2f)
            moveTo(3f, size.height / 2)
            lineTo(size.width / 2, 2f)
            lineTo(size.width - 3f, size.height / 2)
        }
        drawPath(path, Handshake, style = stroke)
    }
}
