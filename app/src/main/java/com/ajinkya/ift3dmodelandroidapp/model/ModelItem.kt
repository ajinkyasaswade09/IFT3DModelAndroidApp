package com.ajinkya.ift3dmodelandroidapp.model

data class ModelItem(
    val id: String,
    val displayName: String,
    val assetPath: String
) {
    companion object {
        val BUNDLED_MODELS = listOf(
            ModelItem("bulb", "Bulb", "models/bulb.glb"),
            ModelItem("fiagena", "Fiagena", "models/fiagena.glb"),
            ModelItem("lungs", "Lungs", "models/lungs.glb"),
            ModelItem("microscope", "Microscope", "models/microscope.glb"),
            ModelItem("solarsystem", "Solar System", "models/solarsystem.glb")
        )
    }
}
