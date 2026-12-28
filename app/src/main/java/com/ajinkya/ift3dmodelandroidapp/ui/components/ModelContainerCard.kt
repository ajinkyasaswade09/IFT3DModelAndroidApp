package com.ajinkya.ift3dmodelandroidapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.LabelOff
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ajinkya.ift3dmodelandroidapp.model.ModelContainerState
import kotlin.math.roundToInt

@Composable
fun ModelContainerCard(
    containerState: ModelContainerState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (containerState.isInteractionMode) Color(0xFFFF9800) else Color(0xFF2196F3)

    Box(
        modifier = modifier
            .offset {
                IntOffset(
                    containerState.positionX.roundToInt(),
                    containerState.positionY.roundToInt()
                )
            }
            .size(containerState.width.dp, containerState.height.dp)
            .pointerInput(containerState.isInteractionMode) {
                if (!containerState.isInteractionMode) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        // 1-finger drag moves container (pan is already in pixels)
                        containerState.positionX += pan.x
                        containerState.positionY += pan.y

                        // 2-finger pinch resizes container
                        if (zoom != 1.0f) {
                            val newW = (containerState.width * zoom).coerceIn(160f, 600f)
                            val newH = (containerState.height * zoom).coerceIn(160f, 600f)
                            containerState.width = newW
                            containerState.height = newH
                        }
                    }
                }
            }
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1E1E))
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
    ) {
        // 3D Model Render View
        Model3DView(
            containerState = containerState,
            modifier = Modifier.fillMaxSize()
        )

        // 2D Part Labels Overlay
        PartLabelsOverlay(
            labels = containerState.labels,
            isVisible = containerState.areLabelsVisible,
            modifier = Modifier.fillMaxSize()
        )

        // Top Action Bar with 3 always-visible buttons
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.TopCenter),
            color = Color(0xCC000000)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = containerState.modelItem.displayName,
                    color = Color.White,
                    fontSize = 13.sp,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.weight(1f))

                // Button 1: Interaction Toggle
                IconButton(
                    onClick = {
                        containerState.isInteractionMode = !containerState.isInteractionMode
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (containerState.isInteractionMode) Icons.Default.OpenInFull else Icons.Default.PanTool,
                        contentDescription = "Interaction Mode",
                        tint = if (containerState.isInteractionMode) Color(0xFFFF9800) else Color.White
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Button 2: Label Toggle
                IconButton(
                    onClick = {
                        containerState.areLabelsVisible = !containerState.areLabelsVisible
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (containerState.areLabelsVisible) Icons.AutoMirrored.Filled.Label else Icons.AutoMirrored.Filled.LabelOff,
                        contentDescription = "Toggle Labels",
                        tint = if (containerState.areLabelsVisible) Color(0xFF00E5FF) else Color.Gray
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Button 3: Close Button
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Container",
                        tint = Color(0xFFFF5252)
                    )
                }
            }
        }
    }
}
