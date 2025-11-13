# Space Shooter - Android Game

A mobile-optimized HTML5 space shooter game built with Astro.js and HTML5 Canvas, designed specifically for Android devices.

## 🎮 Game Features

- **Touch Controls**: Drag your finger to move the spaceship
- **Auto-Fire**: Bullets automatically fire at enemies
- **Enemy Waves**: Red enemy ships spawn continuously from the top
- **Collision Detection**: Bullets destroy enemies, enemies damage your ship
- **Score System**: Earn 10 points for each enemy destroyed
- **Health System**: Start with 100 health, lose 10 per enemy collision
- **Pause Functionality**: Pause button in the top-right corner
- **Game Over Screen**: Shows final score with restart option
- **Responsive Design**: Optimized for various Android screen sizes
- **Smooth Performance**: 60 FPS gameplay using Canvas API

## 🚀 How to Play

1. **Start**: Tap "Start Game" button
2. **Move**: Drag your finger anywhere on the screen to move your ship
3. **Shoot**: Bullets fire automatically
4. **Survive**: Avoid enemy ships and destroy them for points
5. **Pause**: Tap the pause button (⏸) to pause the game

## 🌐 Access the Game

### Local Development
```bash
npm install
npm run dev
```
Then navigate to: `http://localhost:4321/shooter-game`

### Production Build
```bash
npm run build
npm run preview
```

## 📱 Packaging for Android

There are several ways to package this HTML5 game as an Android app:

### Option 1: Capacitor (Recommended)

Capacitor allows you to wrap your web app as a native Android app.

```bash
# Install Capacitor
npm install @capacitor/core @capacitor/cli
npm install @capacitor/android

# Initialize Capacitor
npx cap init

# Build your web app
npm run build

# Add Android platform
npx cap add android

# Copy web assets to Android
npx cap copy android

# Open in Android Studio
npx cap open android
```

Then build the APK in Android Studio.

### Option 2: Cordova

```bash
# Install Cordova
npm install -g cordova

# Create Cordova project
cordova create shooter-game com.yourcompany.shooter SpaceShooter

# Copy your built files to www/ directory
npm run build
cp -r dist/* shooter-game/www/

# Add Android platform
cd shooter-game
cordova platform add android

# Build APK
cordova build android
```

### Option 3: PWA (Progressive Web App)

Convert to a PWA that can be installed on Android devices:

1. Add a `manifest.json` file:
```json
{
  "name": "Space Shooter",
  "short_name": "Shooter",
  "start_url": "/shooter-game",
  "display": "fullscreen",
  "orientation": "portrait",
  "background_color": "#0a0e27",
  "theme_color": "#3b82f6",
  "icons": [
    {
      "src": "/icon-192.png",
      "sizes": "192x192",
      "type": "image/png"
    },
    {
      "src": "/icon-512.png",
      "sizes": "512x512",
      "type": "image/png"
    }
  ]
}
```

2. Add a service worker for offline functionality
3. Users can "Add to Home Screen" from their browser

### Option 4: WebView App

Create a simple Android app with a WebView that loads your game URL.

## 🎨 Game Customization

You can customize the game by editing `/src/pages/shooter-game.astro`:

### Adjust Difficulty
```javascript
const CONFIG = {
  playerSpeed: 5,        // Player movement speed
  bulletSpeed: 8,        // Bullet travel speed
  enemySpeed: 2,         // Enemy descent speed
  enemySpawnRate: 0.02,  // Higher = more enemies (0-1)
  fireRate: 250,         // Milliseconds between shots
  playerSize: 40,        // Player ship size
  enemySize: 35,         // Enemy ship size
  bulletSize: 8,         // Bullet size
};
```

### Change Colors
Look for color values in the code:
- Player ship: `#3b82f6` (blue)
- Enemies: `#ef4444` (red)
- Bullets: `#fbbf24` (yellow)
- Background: `#0a0e27` (dark blue)

### Add Power-ups
You can extend the game by adding:
- Different weapon types
- Shield power-ups
- Speed boosts
- Multiple enemy types
- Boss battles

## 🔧 Technical Details

- **Framework**: Astro.js 5.5.3
- **Rendering**: HTML5 Canvas API
- **Controls**: Touch Events API + Mouse Events (for testing)
- **Animation**: requestAnimationFrame for smooth 60 FPS
- **Styling**: Tailwind CSS for UI elements
- **TypeScript**: Type-safe game logic

## 📊 Performance

- Optimized for mobile devices
- Minimal dependencies (no game libraries needed)
- Efficient collision detection
- Smooth 60 FPS on modern Android devices
- Low memory footprint

## 🐛 Known Issues & Future Improvements

### Potential Improvements:
- Add sound effects and background music
- Implement different enemy types with varied behaviors
- Add boss battles at certain score milestones
- Include power-ups (shields, rapid fire, etc.)
- Add particle effects for explosions
- Implement difficulty progression
- Add leaderboard/high score system
- Support landscape orientation
- Add vibration feedback on Android

## 📄 License

This game is part of the Astro Netlify Platform Starter project.

## 🤝 Contributing

Feel free to fork and enhance the game! Some ideas:
- Add more enemy patterns
- Create different levels
- Add multiplayer support
- Implement achievements
- Add different game modes

## 📞 Support

For issues or questions, please refer to the main project README or create an issue in the repository.

---

**Enjoy the game! 🚀**
