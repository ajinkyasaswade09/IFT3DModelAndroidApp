package com.ajinkya.ift3dmodelandroidapp.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class PartLabel(
    val nodeIndex: Int,
    val nodeName: String,
    val labelText: String,
    val positionX: Float,
    val positionY: Float,
    val positionZ: Float
) {
    // Observable screen coordinates updated during camera projection
    var screenX by mutableFloatStateOf(0f)
    var screenY by mutableFloatStateOf(0f)
    var isVisibleOnScreen by mutableStateOf(false)
}
