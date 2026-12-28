package com.ajinkya.ift3dmodelandroidapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.ajinkya.ift3dmodelandroidapp.model.GlbParser
import com.ajinkya.ift3dmodelandroidapp.model.ModelContainerState
import com.ajinkya.ift3dmodelandroidapp.ui.components.AddModelDialog
import com.ajinkya.ift3dmodelandroidapp.ui.components.ModelContainerCard
import com.ajinkya.ift3dmodelandroidapp.ui.theme.IFT3DModelAndroidAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IFT3DModelAndroidAppTheme {
                Main3DModelCanvasScreen()
            }
        }
    }
}

@Composable
fun Main3DModelCanvasScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val containers = remember { mutableStateListOf<ModelContainerState>() }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (containers.size >= 5) {
                        Toast.makeText(
                            context,
                            "Maximum 5 models loaded on screen for optimal performance",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@ExtendedFloatingActionButton
                    }
                    showAddDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add Model") },
                text = { Text("Add Model") },
                containerColor = Color(0xFF2196F3),
                contentColor = Color.White
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF121212))
        ) {
            // Render active model containers keyed by stable ID so closing one disposes only its SceneView
            containers.forEach { containerState ->
                key(containerState.id) {
                    ModelContainerCard(
                        containerState = containerState,
                        onClose = {
                            containers.remove(containerState)
                        }
                    )
                }
            }

            // Prompt if no models added yet
            if (containers.isEmpty()) {
                Text(
                    text = "Tap 'Add Model' to load 3D models onto canvas",
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showAddDialog) {
        AddModelDialog(
            onDismissRequest = { showAddDialog = false },
            onModelSelected = { modelItem ->
                // Stagger initial container positions so they don't overlap completely
                val cascadeIndex = containers.size
                val startX = (20 + (cascadeIndex * 30)).toFloat()
                val startY = (40 + (cascadeIndex * 30)).toFloat()

                val newState = ModelContainerState(
                    id = "${modelItem.id}_${System.currentTimeMillis()}",
                    modelItem = modelItem,
                    initialX = startX,
                    initialY = startY,
                    initialWidth = 260f,
                    initialHeight = 260f
                )

                containers.add(newState)

                // Parse GLB part labels off the main thread
                coroutineScope.launch {
                    val parsedLabels = withContext(Dispatchers.IO) {
                        GlbParser.parseLabelsFromAsset(context, modelItem.assetPath)
                    }
                    if (containers.contains(newState)) {
                        newState.labels.addAll(parsedLabels)
                    }
                }
            }
        )
    }
}
