package com.ajinkya.ift3dmodelandroidapp.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class ModelContainerState(
    val id: String,
    val modelItem: ModelItem,
    initialX: Float = 0f,
    initialY: Float = 0f,
    initialWidth: Float = 280f,
    initialHeight: Float = 280f
) {
    var positionX by mutableFloatStateOf(initialX)
    var positionY by mutableFloatStateOf(initialY)
    var width by mutableFloatStateOf(initialWidth)
    var height by mutableFloatStateOf(initialHeight)

    var isInteractionMode by mutableStateOf(false)
    var areLabelsVisible by mutableStateOf(false)

    val labels = mutableStateListOf<PartLabel>()
}
