# FNAF Hytale UI Recreation

A Hytale server plugin that recreates the classic FNAF (Five Nights at Freddy's) office experience using Hytale's UI system. This project demonstrates advanced usage of Hytale's `.ui` file format, interactive pages, and component-based architecture.

## 🎮 Overview

This plugin brings the iconic security office experience to Hytale, featuring:
- **Animated Fan** - Spinning desk fan with frame-by-frame animation
- **Interactive Doors** - Left and right security doors with open/close animations
- **Light Controls** - Hallway lights that can be toggled on/off
- **Dynamic Button States** - Visual feedback for door/light button panels
- **Narrator Audio** - Night 1 phone call audio playback

## 📁 Project Structure

```
fnaf-hytale/
├── build.gradle.kts              # Gradle build configuration
├── settings.gradle.kts           # Gradle settings
├── gradlew / gradlew.bat         # Gradle wrapper scripts
├── README.md                     # This file
│
├── libs/
│   └── HytaleServer.jar          # Hytale Server API (compile-only)
│
└── src/
    └── main/
        ├── java/
        │   └── me/internalizable/fnaf/
        │       │
        │       ├── FnafHytale.java           # Plugin entry point
        │       ├── FnafGui.java              # Main UI coordinator
        │       ├── FnafAction.java           # UI action enum
        │       ├── FnafEventData.java        # Event data codec
        │       │
        │       ├── animation/
        │       │   └── AnimationScheduler.java   # Animation timing manager
        │       │
        │       ├── audio/
        │       │   └── OfficeSoundManager.java   # Sound playback handler
        │       │
        │       ├── command/
        │       │   └── FnafCommand.java          # /fnaf command
        │       │
        │       └── component/
        │           ├── OfficeComponent.java          # Base component interface
        │           ├── FanComponent.java             # Animated fan
        │           ├── DoorComponent.java            # Door animations (L/R)
        │           ├── LightButtonComponent.java     # Light button panel (L/R)
        │           └── OfficeLightingComponent.java  # Office light overlays
        │
        └── resources/
            ├── manifest.json                 # Plugin manifest
            │
            ├── Common/
            │   ├── Sounds/
            │   │   └── NPC/FNAF/Narrator/
            │   │       └── Narrator_Night1.ogg   # Night 1 phone call
            │   │
            │   └── UI/Custom/
            │       ├── Common/FNAF/Office/
            │       │   ├── Office_NoLight.png        # Base office (no lights)
            │       │   ├── Office_LightLeft.png      # Left hallway lit
            │       │   ├── Office_LightRight.png     # Right hallway lit
            │       │   │
            │       │   ├── Fan/
            │       │   │   ├── Fan_1.png             # Fan frame 1
            │       │   │   ├── Fan_2.png             # Fan frame 2
            │       │   │   └── Fan_3.png             # Fan frame 3
            │       │   │
            │       │   ├── Door/
            │       │   │   ├── Left/
            │       │   │   │   ├── LeftDoorOpen.png
            │       │   │   │   ├── LeftDoorClosed.png
            │       │   │   │   └── LeftDoor_Frame_00-12.png
            │       │   │   └── Right/
            │       │   │       ├── RightDoorOpen.png
            │       │   │       ├── RightDoorClosed.png
            │       │   │       └── RightDoor_Frame_00-12.png
            │       │   │
            │       │   └── Light/
            │       │       ├── Left/
            │       │       │   ├── DoorOpen_LightOff.png
            │       │       │   ├── DoorOpen_LightOn.png
            │       │       │   ├── DoorClosed_LightOff.png
            │       │       │   └── DoorClosed_LightOn.png
            │       │       └── Right/
            │       │           └── (same as Left)
            │       │
            │       └── Pages/
            │           └── FNAFPage.ui           # Main UI layout
            │
            └── Server/Audio/
                ├── AudioCategories/NPC/
                │   └── AudioCat_NPC_FNAF.json
                └── SoundEvents/SFX/NPC/FNAF/
                    └── (sound event definitions)
```

## 🏗️ Architecture

### Component-Based Design

The project follows **Single Responsibility Principle** with a clean component architecture:

```
┌─────────────────────────────────────────────────────────────┐
│                        FnafGui                              │
│                   (Main Coordinator)                        │
│  - Orchestrates all components                              │
│  - Handles user events                                      │
│  - Manages animation schedulers                             │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐   ┌─────────────────┐   ┌─────────────────┐
│ FanComponent  │   │ DoorComponent   │   │ LightButton     │
│               │   │ (Left & Right)  │   │ Component (L/R) │
│ - 3 frame     │   │ - 15 frame      │   │ - 4 states      │
│   animation   │   │   animation     │   │ - Door/light    │
│ - 100ms tick  │   │ - 50ms tick     │   │   combination   │
└───────────────┘   └────────┬────────┘   └────────┬────────┘
                             │                     │
                             ▼                     ▼
                    ┌─────────────────────────────────────┐
                    │      OfficeLightingComponent        │
                    │  - Left/Right hallway light overlays│
                    └─────────────────────────────────────┘
```

### Key Design Patterns

| Pattern | Usage |
|---------|-------|
| **Composition** | FnafGui composes all UI components |
| **Strategy** | Components implement `OfficeComponent` interface |
| **Observer** | Door state callbacks notify light components |
| **Supplier** | Light button queries door state lazily |

## 🎨 UI Layout (FNAFPage.ui)

The UI is designed at **1600x720** native resolution with the following layers:

```
Layer Order (back to front):
1. Office_NoLight.png      - Base background (always visible)
2. Office_LightLeft.png    - Left hallway lighting (toggleable)
3. Office_LightRight.png   - Right hallway lighting (toggleable)
4. Fan_1/2/3.png          - Animated fan overlay
5. Door frames            - Left/right door animations
6. Button containers      - Interactive door/light buttons
```

### Interactive Elements

| Element | Position | Size | Action |
|---------|----------|------|--------|
| Left Door Button | Bottom: 274, Right: 1535 | 38x54 | Toggle left door |
| Left Light Button | Top: 91, Left: 14 | 39x54 | Toggle left light |
| Right Door Button | Bottom: 274, Right: 26 | 38x54 | Toggle right door |
| Right Light Button | Top: 90, Left: 3 | 39x55 | Toggle right light |

## 🔧 Building

```bash
# Build the plugin
./gradlew build

# Output JAR location
build/libs/fnaf-hytale-1.0.0-SNAPSHOT.jar
```

## 🚀 Usage

1. Place the built JAR in your Hytale server's `plugins/` folder
2. Ensure all resource assets are properly copied
3. Start the server
4. Use the command: `/fnaf <player>` to start the experience

## 📝 Technical Notes

### Animation Timing
- **Fan Animation**: 100ms per frame (10 FPS)
- **Door Animation**: 50ms per frame (20 FPS)
- **Interaction Cooldown**: 300ms pause on fan after user input

### Threading Model
- Separate `ScheduledExecutorService` for fan and door animations
- Daemon threads with descriptive names (`FNAF-Fan-Animator`, etc.)
- Thread-safe state management with `volatile` fields

### Event Handling
Uses Hytale's `InteractiveCustomUIPage` with `BuilderCodec` for event deserialization:
```java
// Event binding example
events.addEventBinding(
    CustomUIEventBindingType.Activating,
    "#LeftDoorButton",
    new EventData().append("Action", FnafAction.ToggleLeftDoor.name())
);
```

## 🎯 Features Roadmap

- [x] Office background with lighting system
- [x] Animated desk fan
- [x] Left/right door animations
- [x] Light button panel states
- [x] Narrator audio playback
- [ ] Camera system
- [ ] Animatronic AI
- [ ] Power management
- [ ] Multiple nights

## 📄 License

This is a fan recreation for educational purposes. Five Nights at Freddy's is a trademark of Scott Cawthon.

## 🤝 Contributing

Contributions are welcome! Please follow the existing code style and architecture patterns.

---

*Built with ❤️ for the Hytale community*

