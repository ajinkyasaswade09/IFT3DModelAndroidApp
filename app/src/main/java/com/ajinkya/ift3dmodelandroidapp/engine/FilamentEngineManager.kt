package com.ajinkya.ift3dmodelandroidapp.engine

import android.content.Context
import com.google.android.filament.Engine
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.loaders.ModelLoader
import io.github.sceneview.utils.OpenGL

import android.annotation.SuppressLint

@SuppressLint("StaticFieldLeak")
object FilamentEngineManager {
    @Volatile
    private var sharedEngine: Engine? = null

    @Volatile
    private var sharedModelLoader: ModelLoader? = null

    @Volatile
    private var sharedMaterialLoader: MaterialLoader? = null

    fun getEngine(): Engine {
        return sharedEngine ?: synchronized(this) {
            sharedEngine ?: Engine.create(OpenGL.createEglContext()).also { sharedEngine = it }
        }
    }

    fun getModelLoader(context: Context): ModelLoader {
        return sharedModelLoader ?: synchronized(this) {
            sharedModelLoader ?: ModelLoader(getEngine(), context.applicationContext).also {
                sharedModelLoader = it
            }
        }
    }

    fun getMaterialLoader(context: Context): MaterialLoader {
        return sharedMaterialLoader ?: synchronized(this) {
            sharedMaterialLoader ?: MaterialLoader(getEngine(), context.applicationContext).also {
                sharedMaterialLoader = it
            }
        }
    }
}
