package com.ajinkya.ift3dmodelandroidapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajinkya.ift3dmodelandroidapp.model.PartLabel
import kotlin.math.roundToInt

@Composable
fun PartLabelsOverlay(
    labels: List<PartLabel>,
    isVisible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return

    val density = LocalDensity.current

    Box(modifier = modifier.fillMaxSize()) {
        val visibleLabels = labels.filter { it.isVisibleOnScreen }

        // Draw connector lines and anchor dots
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (label in visibleLabels) {
                val anchor = Offset(label.screenX, label.screenY)
                val lineLengthPx = with(density) { 32.dp.toPx() }
                val labelBoxTarget = Offset(anchor.x + lineLengthPx, anchor.y - lineLengthPx)

                // Anchor dot
                drawCircle(
                    color = Color(0xFF00E5FF),
                    radius = with(density) { 4.dp.toPx() },
                    center = anchor
                )

                // Connector line
                drawLine(
                    color = Color(0xFF00E5FF),
                    start = anchor,
                    end = labelBoxTarget,
                    strokeWidth = with(density) { 1.5.dp.toPx() }
                )
            }
        }

        // Draw 2D label text cards
        for (label in visibleLabels) {
            val offsetXPx = label.screenX + with(density) { 32.dp.toPx() }
            val offsetYPx = label.screenY - with(density) { 44.dp.toPx() }

            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetXPx.roundToInt(), offsetYPx.roundToInt()) }
                    .background(
                        color = Color(0xDD121212),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = Color(0xFF00E5FF),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = label.labelText,
                    color = Color.White,
                    fontSize = 11.sp
                )
            }
        }
    }
}
