package com.ajinkya.ift3dmodelandroidapp.ui.components

import android.content.Context
import android.graphics.PixelFormat
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.ajinkya.ift3dmodelandroidapp.engine.FilamentEngineManager
import com.ajinkya.ift3dmodelandroidapp.model.ModelContainerState
import com.ajinkya.ift3dmodelandroidapp.model.PartLabel
import com.google.android.filament.View as FilamentView
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.ModelNode
import kotlin.math.abs

@Composable
fun Model3DView(
    containerState: ModelContainerState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sceneView = remember {
        SceneView(
            context = context,
            sharedEngine = FilamentEngineManager.getEngine(),
            sharedModelLoader = FilamentEngineManager.getModelLoader(context),
            sharedMaterialLoader = FilamentEngineManager.getMaterialLoader(context)
        ).apply {
            setZOrderOnTop(false)
            setZOrderMediaOverlay(false)
            holder.setFormat(PixelFormat.TRANSLUCENT)
            // Disable SceneView's built-in camera manipulator so it never mixes with Container Mode
            cameraManipulator = null
            // Tune Filament View for smooth performance with up to 5 concurrent models on low-end GPUs
            view.setShadowingEnabled(false)
            view.antiAliasing = FilamentView.AntiAliasing.NONE
            view.multiSampleAntiAliasingOptions = view.multiSampleAntiAliasingOptions.apply {
                enabled = false
            }
            view.ambientOcclusionOptions = view.ambientOcclusionOptions.apply {
                enabled = false
            }
            view.bloomOptions = view.bloomOptions.apply {
                enabled = false
            }
            view.dynamicResolutionOptions = view.dynamicResolutionOptions.apply {
                enabled = true
                minScale = 0.5f
                maxScale = 1.0f
            }
        }
    }

    val modelNodeRef = remember { mutableMapOf<String, ModelNode>() }

    // Load 3D model instance into shared scene
    LaunchedEffect(containerState.modelItem.assetPath) {
        modelNodeRef.remove("model")?.let { oldNode ->
            runCatching { sceneView.removeChildNode(oldNode) }
            runCatching { oldNode.destroy() }
        }
        val modelInstance = sceneView.modelLoader.createModelInstance(
            assetFileLocation = containerState.modelItem.assetPath
        )
        if (modelInstance != null) {
            val modelNode = ModelNode(
                modelInstance = modelInstance,
                scaleToUnits = 1.0f
            )
            modelNode.position = Position(0f, 0f, 0f)
            sceneView.addChildNode(modelNode)
            modelNodeRef["model"] = modelNode
        }
    }

    // High-performance native onFrame callback (runs right before frame render, zero coroutines/delays)
    DisposableEffect(containerState.areLabelsVisible, containerState.isInteractionMode) {
        sceneView.onFrame = { _ ->
            val node = modelNodeRef["model"]
            if (node != null && containerState.areLabelsVisible && containerState.labels.isNotEmpty()) {
                projectLabelsToScreen(sceneView, node, containerState.labels)
            }
        }
        onDispose {
            sceneView.onFrame = null
        }
    }

    val gestureHandler = remember {
        InteractionGestureHandler(context) { deltaYaw, deltaPitch, zoomFactor ->
            val node = modelNodeRef["model"] ?: return@InteractionGestureHandler
            val currentRot = node.rotation
            val newYaw = currentRot.y + deltaYaw
            val newPitch = (currentRot.x + deltaPitch).coerceIn(-85f, 85f)
            node.rotation = Rotation(newPitch, newYaw, currentRot.z)

            val currentScale = node.scale
            val newScale = (currentScale.x * zoomFactor).coerceIn(0.2f, 5.0f)
            node.scale = Scale(newScale)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sceneView.onFrame = null
            val node = modelNodeRef.remove("model")
            if (node != null) {
                // SceneView.onDetachedFromWindow() may have already destroyed the Scene before onDispose runs.
                runCatching { sceneView.removeChildNode(node) }
                runCatching { node.destroy() }
            }
            runCatching { sceneView.destroy() }
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = {
                sceneView.apply {
                    setOnTouchListener { _, event ->
                        if (containerState.isInteractionMode) {
                            gestureHandler.onTouchEvent(event)
                            true
                        } else {
                            false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.isEnabled = containerState.isInteractionMode
            }
        )
    }
}

private class InteractionGestureHandler(
    context: Context,
    private val onTransform: (deltaYaw: Float, deltaPitch: Float, zoomFactor: Float) -> Unit
) {
    private var lastTouchX = 0f
    private var lastTouchY = 0f
    private var isDragging = false

    private val scaleDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(detector: ScaleGestureDetector): Boolean {
            val scaleFactor = detector.scaleFactor
            if (scaleFactor.isFinite() && scaleFactor > 0f) {
                onTransform(0f, 0f, scaleFactor)
            }
            return true
        }
    })

    fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)

        if (scaleDetector.isInProgress) {
            isDragging = false
            return true
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastTouchX = event.x
                lastTouchY = event.y
                isDragging = true
            }
            MotionEvent.ACTION_MOVE -> {
                if (isDragging && event.pointerCount == 1) {
                    val dx = event.x - lastTouchX
                    val dy = event.y - lastTouchY
                    lastTouchX = event.x
                    lastTouchY = event.y

                    val deltaYaw = dx * 0.4f
                    val deltaPitch = dy * 0.4f
                    onTransform(deltaYaw, deltaPitch, 1.0f)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isDragging = false
            }
        }
        return true
    }
}

private fun projectLabelsToScreen(
    sceneView: SceneView,
    modelNode: ModelNode,
    labels: List<PartLabel>
) {
    val width = sceneView.width.toFloat()
    val height = sceneView.height.toFloat()
    if (width <= 0f || height <= 0f) return

    val cameraNode = sceneView.cameraNode

    val modelWorldMatrix = modelNode.worldTransform
    val viewMatrix = cameraNode.viewTransform
    val projectionMatrix = cameraNode.projectionTransform

    val mvp = projectionMatrix * viewMatrix * modelWorldMatrix

    for (label in labels) {
        val posVec = dev.romainguy.kotlin.math.Float4(label.positionX, label.positionY, label.positionZ, 1.0f)
        val clipVec = mvp * posVec

        val w = clipVec.w
        if (w > 0.001f) {
            val ndcX = clipVec.x / w
            val ndcY = clipVec.y / w
            val ndcZ = clipVec.z / w

            if (ndcX in -1.5f..1.5f && ndcY in -1.5f..1.5f && ndcZ in -1.0f..1.0f) {
                val screenX = (ndcX + 1.0f) * 0.5f * width
                val screenY = (1.0f - ndcY) * 0.5f * height

                if (abs(screenX - label.screenX) > 0.5f) {
                    label.screenX = screenX
                }
                if (abs(screenY - label.screenY) > 0.5f) {
                    label.screenY = screenY
                }
                if (!label.isVisibleOnScreen) {
                    label.isVisibleOnScreen = true
                }
                continue
            }
        }
        if (label.isVisibleOnScreen) {
            label.isVisibleOnScreen = false
        }
    }
}
