# IFT3DModelAndroidApp

An Android application built with **Jetpack Compose**, **Material 3**, and **SceneView (Google Filament)** for displaying and interacting with multiple bundled `.glb` (glTF 2.0 binary) 3D models on a single freeform canvas, complete with floating draggable/resizable containers and projected 2D part labels parsed directly from GLB metadata.

---

## Features

- **Multi-Model Freeform Canvas**: Spawn multiple 3D model cards on a dark canvas (`#121212`), staggered automatically so newly added models do not completely overlap.
- **Shared Filament Engine & Low-End Optimization**: Uses a thread-safe singleton (`FilamentEngineManager`) to share a single Filament `Engine`, `ModelLoader`, and `MaterialLoader` across all active `SceneView` instances. Each `SceneView` disables shadowing, MSAA, ambient occlusion, and bloom, and enables dynamic resolution (`0.5x–1.0x`) for smooth rendering with up to 5 models on low-end devices.
- **Two Interaction Modes per Card** (visually indicated by border color; modes never mix because SceneView's built-in `cameraManipulator` is disabled and touch routing is gated by `isInteractionMode`):
  - **Container Mode** (Blue border `#2196F3`): Drag with one finger to move the card (1:1 pixel tracking); pinch with two fingers to resize it (`160dp`–`600dp`).
  - **3D Interaction Mode** (Orange border `#FF9800`): Drag with one finger to orbit/rotate the model (`pitch` clamped to `±85°`); pinch with two fingers to zoom (`0.2x`–`5.0x`).
- **GLB Part Label Parsing & Live 2D Overlay**: Parses the JSON chunk of `.glb` files off the main thread (`Dispatchers.IO`) in pure Kotlin (`GlbParser`) to extract node labels from `extras.prop` and `translation` vectors, then projects them to Compose `State`-backed 2D screen coordinates (`PartLabel`) with cyan connector lines and floating text badges.
- **5-Model Cap & Clean Resource Disposal**: Enforces a maximum of 5 concurrent model containers (showing a Toast if the limit is reached) and keys each container by its stable `id` so closing any card cleanly destroys only its `ModelNode` and `SceneView`.

---

## Bundled 3D Models

All bundled assets live in `app/src/main/assets/models/` as glTF v2 binary (`.glb`) files:

| Display Name | Asset Path | Size | Nodes | Labeled Parts | Extracted Labels (`extras.prop`) |
| :--- | :--- | ---: | ---: | ---: | :--- |
| **Bulb** | `models/bulb.glb` | 2.1 MB | 12 | 6 | Filament, Glass Bulb, Support Wires, Glass Mount, Metal Base, Insulator |
| **Fiagena** | `models/fiagena.glb` | 5.2 MB | 109 | 7 | Hook, Hook Filament junction, L ring, P ring, MS ring, filament, Helical structure |
| **Lungs** | `models/lungs.glb` | 1.8 MB | 21 | 5 | Larynx, Trachea, Main bronchus, Bronchial tree, Lung |
| **Microscope** | `models/microscope.glb` | 1.6 MB | 264 | 12 | Eyepiece, Body Tube, Revolving Nosepiece, Objective Lenses, Stage, Diaphragm, Illuminator, Base, Stage Clip, Arm, Fine Adjustment Knob, Coarse Adjustment Knob |
| **Solar System** | `models/solarsystem.glb` | 5.6 MB | 35 | 9 | Mercury, venus, Earth, mars, Jupiter, Saturn, Uranus, Neptune, Bronchial tree *(stray asset label)* |

---

## Tech Stack & Build Configuration

| Component | Version / Setting |
| :--- | :--- |
| **Application ID / Namespace** | `com.ajinkya.ift3dmodelandroidapp` |
| **Language** | Kotlin `2.2.10` (Compose Compiler plugin) |
| **UI Framework** | Jetpack Compose (BOM `2026.02.01`), Material 3, Material Icons Extended |
| **3D Rendering** | SceneView `io.github.sceneview:sceneview:2.2.1` (Filament + OpenGL ES) |
| **Android Gradle Plugin** | `9.3.3` |
| **Gradle Wrapper** | `9.5.0` (configuration cache enabled) |
| **JDK / Bytecode** | Gradle Daemon JVM toolchain `21`; Java `11` source/target compatibility |
| **SDK Versions** | `compileSdk = 37`, `targetSdk = 36`, `minSdk = 24` |
| **Testing** | JUnit `4.13.2`, AndroidX Test Ext JUnit `1.3.0`, Espresso `3.7.0`, Compose UI Test |

---

## Prerequisites & Getting Started

### Prerequisites
- **Android Studio** supporting AGP `9.3.3` and Android SDK Platform `37`
- **JDK 21** (configured automatically via the Foojay toolchain resolver in `settings.gradle.kts` / `gradle/gradle-daemon-jvm.properties`)
- An **Android device or emulator** running **API 24+** with OpenGL ES support (physical device recommended for smoother multi-model Filament rendering)

### Open & Run in Android Studio
1. Open the project root directory (`IFT3DModelAndroidApp`) in Android Studio.
2. Allow Gradle sync to complete.
3. Select an emulator or connected physical device and run the `app` configuration.

### Build from Command Line
```bash
# Build debug APK
./gradlew assembleDebug

# Install debug APK on a connected device/emulator
./gradlew installDebug

# Build release APK (minification/optimization currently disabled in app/build.gradle.kts)
./gradlew assembleRelease
```

---

## Using the App

1. Tap the **Add Model** floating action button in the bottom-right corner.
2. Select one of the bundled 3D models from the dialog.
3. Use the card's top action bar buttons:
   - **Hand / Expand icon** — Toggle between **Container Mode** (blue border: drag to move, pinch to resize) and **3D Interaction Mode** (orange border: drag to rotate, pinch to zoom).
   - **Label icon** — Show or hide the 2D part label overlay for that model.
   - **Close (`X`) icon** — Remove the model card and destroy its `SceneView`.

---

## Project Structure

```text
IFT3DModelAndroidApp/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/models/          # Bundled .glb 3D model files
│       │   ├── java/com/ajinkya/ift3dmodelandroidapp/
│       │   │   ├── MainActivity.kt     # Edge-to-edge host, canvas screen, Add Model FAB & state
│       │   │   ├── engine/
│       │   │   │   └── FilamentEngineManager.kt  # Shared Engine, ModelLoader, MaterialLoader
│       │   │   ├── model/
│       │   │   │   ├── GlbParser.kt              # Pure-Kotlin glTF 2.0 binary JSON chunk parser
│       │   │   │   ├── ModelContainerState.kt    # Observable position, size, mode & label state
│       │   │   │   ├── ModelItem.kt              # Model metadata & BUNDLED_MODELS registry
│       │   │   │   └── PartLabel.kt              # Node label data & projected 2D coordinates
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── AddModelDialog.kt     # Dialog listing BUNDLED_MODELS
│       │   │       │   ├── Model3DView.kt        # SceneView wrapper, touch rotation/zoom & projection
│       │   │       │   ├── ModelContainerCard.kt # Draggable/resizable card with top action bar
│       │   │       │   └── PartLabelsOverlay.kt  # Canvas connector lines & floating label chips
│       │   │       └── theme/                    # Material 3 color scheme & typography
│       │   └── res/
│       ├── test/java/com/ajinkya/ift3dmodelandroidapp/
│       │   ├── GlbParserTest.kt        # Synthetic GLB & bundled asset parsing unit tests
│       │   └── ExampleUnitTest.kt
│       └── androidTest/java/com/ajinkya/ift3dmodelandroidapp/
│           └── ExampleInstrumentedTest.kt
├── gradle/
│   ├── libs.versions.toml              # Version catalog
│   ├── gradle-daemon-jvm.properties
│   └── wrapper/
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

---

## GLB Part Label Format & Adding Models

### Expected Metadata Format
`GlbParser` validates the 12-byte GLB header (`magic == 0x46546C67` / `"glTF"`), reads the first chunk if its type is `JSON` (`0x4E4F534A`), and scans each entry inside the top-level `"nodes"` array for `extras.prop`. Nodes with a non-empty `prop` string become `PartLabel` instances using the node's `translation` array (defaulting to `[0, 0, 0]`):

```json
{
  "nodes": [
    {
      "name": "Piston",
      "translation": [0.2, 1.4, 0.0],
      "extras": {
        "prop": "Piston head"
      }
    }
  ]
}
```

### Adding a New Bundled Model
1. Place your `.glb` file inside `app/src/main/assets/models/`.
2. Register it in `ModelItem.BUNDLED_MODELS` in `app/src/main/java/com/ajinkya/ift3dmodelandroidapp/model/ModelItem.kt`:
   ```kotlin
   ModelItem("my_model", "My Model", "models/my_model.glb")
   ```
3. Run `./gradlew test` to verify `GlbParserTest.testParseBundledGlbFiles` parses it without errors.

---

## Testing

```bash
# Run local JVM unit tests (includes GlbParserTest)
./gradlew test

# Run instrumented tests on a connected device or emulator
./gradlew connectedAndroidTest
```

- `GlbParserTest.testParseSyntheticGlb` constructs an in-memory GLB binary and asserts node name, `extras.prop` text, and `translation` coordinates.
- `GlbParserTest.testParseBundledGlbFiles` parses every `.glb` file under `app/src/main/assets/models/` and prints its labeled part count.

---

## Notes

- **Bundled asset quirk**: `solarsystem.glb` contains a stray `"Bronchial tree"` label in one of its glTF node extras.
- **Release optimization**: `app/build.gradle.kts` currently sets `optimization { enable = false }` for the `release` build type.
