# Galaxy Shooter - Android Game

A space shooter game for Android built with Kotlin and Canvas API.



**You can view the source code at: [Galaxy Shooter](https://appsgm.com/code/galaxy-shooter-android-game)**

## Features

- **Smooth 60FPS gameplay**
- **Touch controls** - Drag to move your ship
- **Auto-fire** - Focus on dodging enemies
- **6 enemy types** with different behaviors:
  - Basic (red) - Standard enemy
  - Fast (orange) - Quick and agile
  - Tank (purple) - Heavy armor
  - Shooter (magenta) - Fires bullets
  - Elite (green) - Advanced attacks
  - Boss (red) - Massive health
- **5 power-ups**:
  - Health (red) - Restore HP
  - Weapon (yellow) - Upgrade firepower
  - Shield (cyan) - Temporary invincibility
  - Speed (green) - Move faster
  - Bomb (magenta) - Destroy all enemies
- **Level progression** - Enemies get harder
- **Particle effects** - Explosions and hits
- **Immersive fullscreen** - No distractions

## How to Build

### Requirements
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 34
- Kotlin 1.9.0

### Steps

1. Open Android Studio
2. Select "Open an existing Android Studio project"
3. Navigate to the `GalaxyShooterAndroid` folder
4. Wait for Gradle sync to complete
5. Connect your Android device or start an emulator
6. Click the Run button (▶) or press Shift+F10

### Build APK

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (requires signing)
./gradlew assembleRelease
```

The APK will be in `app/build/outputs/apk/`

## Controls

- **Touch and drag** anywhere on screen to move your ship
- Your ship will follow your finger
- **Auto-fire** is always active
- **Tap** when on start/game over screen to begin

## Game Structure

```
app/src/main/java/com/galaxyshooter/
├── GameActivity.kt          # Main activity
├── GameView.kt              # SurfaceView for rendering
├── game/
│   ├── GameEngine.kt        # Main game logic
│   └── AssetManager.kt      # Asset loading
└── entities/
    ├── Player.kt            # Player ship
    ├── Enemy.kt             # Enemy types
    ├── Bullet.kt            # Projectiles
    ├── PowerUp.kt           # Power-ups
    ├── Particle.kt          # Visual effects
    ├── Explosion.kt         # Explosion effects
    └── Star.kt              # Background stars
```

## Customization

### Change Difficulty
Edit `GameEngine.kt`:
- `spawnInterval` - Enemy spawn rate
- Enemy `health`, `speed` values
- `shootInterval` - Enemy fire rate

### Add New Enemy Types
1. Add new type to `EnemyType` enum
2. Add configuration in `Enemy.init`
3. Add drawing method

### Change Colors
Edit color values in entity classes or use `colors.xml`

## License

MIT License - Feel free to use and modify!
