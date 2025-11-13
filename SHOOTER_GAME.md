# Space Shooter - Android Mobile Game

A fast-paced space shooter game optimized for Android devices, built with HTML5 Canvas and JavaScript.

## Features

### Core Gameplay
- **Touch Controls**: Intuitive joystick for movement and fire button for shooting
- **Progressive Difficulty**: Wave-based system that gets harder as you progress
- **Multiple Enemy Types**: 3 different enemy types with varying difficulty and abilities
- **Health System**: Player health with damage from enemy collisions and bullets
- **Scoring System**: Earn points by destroying enemies (more points for tougher enemies)
- **Visual Effects**: Explosions, particles, glowing effects, and animated stars

### Game Mechanics
- **Player Ship**:
  - Move in any direction using the left joystick
  - Auto-fire by holding the fire button
  - 100 HP starting health
  - Health regenerates +20 HP after each wave

- **Enemies**:
  - **Type 1 (Purple)**: Basic enemy, 2 HP, 10 points
  - **Type 2 (Orange)**: Medium enemy, 4 HP, shoots back, 20 points
  - **Type 3 (Red)**: Hard enemy, 6 HP, shoots frequently, 30 points

- **Wave System**:
  - Enemies spawn faster and more frequently as waves progress
  - Harder enemy types appear in later waves
  - Survive and destroy all enemies to advance

### Mobile Optimizations
- Responsive canvas that adapts to screen size
- Touch-optimized controls with visual feedback
- Prevented scrolling and zooming for immersive gameplay
- Full-screen capable on mobile browsers
- No text selection or context menus during gameplay

## How to Play

### Starting the Game
1. Navigate to `/shooter-game` in your browser
2. Read the instructions on the start screen
3. Tap "START GAME" to begin

### Controls
- **Left Joystick** (bottom-left): Move your ship in any direction
- **Fire Button** (bottom-right): Hold to continuously shoot

### Objective
- Destroy all enemies in each wave
- Avoid enemy bullets and collisions
- Survive as many waves as possible
- Achieve the highest score

## Running the Game

### Development
```bash
npm install
npm run dev
```
Then visit `http://localhost:4321/shooter-game`

### Production Build
```bash
npm run build
npm run preview
```

### Deploy to Netlify
This project is already configured for Netlify deployment. Simply push to your repository connected to Netlify, or use:
```bash
netlify deploy --prod
```

## Converting to Native Android App

To convert this web game into a native Android app, you have several options:

### Option 1: WebView Wrapper (Easiest)
Use a tool like:
- **Apache Cordova**: `cordova create MyShooterGame`
- **Capacitor**: `npm install @capacitor/core @capacitor/android`
- **Ionic**: Build with Ionic framework

### Option 2: PWA (Progressive Web App)
Add a manifest.json and service worker to make it installable:
```json
{
  "name": "Space Shooter",
  "short_name": "Shooter",
  "start_url": "/shooter-game",
  "display": "fullscreen",
  "orientation": "portrait",
  "theme_color": "#000428",
  "background_color": "#000000",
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

### Option 3: Export with PhoneGap Build
1. Create a config.xml file
2. Upload to PhoneGap Build
3. Download the compiled APK

## Technical Details

### Technologies
- **HTML5 Canvas**: For rendering graphics
- **JavaScript**: Pure vanilla JS, no framework dependencies
- **CSS3**: For UI styling and responsive design
- **Touch Events API**: For mobile touch controls

### Performance
- Optimized game loop using `requestAnimationFrame`
- Efficient collision detection
- Object pooling for bullets and particles
- Minimal DOM manipulation during gameplay

### Browser Compatibility
- Chrome/Chromium (recommended)
- Firefox
- Safari (iOS)
- Samsung Internet
- Any modern mobile browser with Canvas support

## Game Architecture

```
Game Loop (60 FPS)
├── Update Phase
│   ├── Update Player Position
│   ├── Update Bullets
│   ├── Update Enemies
│   ├── Spawn New Enemies
│   ├── Check Collisions
│   └── Update Effects
└── Render Phase
    ├── Clear Canvas
    ├── Draw Background Stars
    ├── Draw Player
    ├── Draw Enemies
    ├── Draw Bullets
    └── Draw Effects
```

## Customization

You can easily customize the game by modifying these variables in the code:

```javascript
// Player settings
player.speed = 5;           // Movement speed
player.fireRate = 200;      // Milliseconds between shots
player.maxHealth = 100;     // Starting health

// Difficulty
const spawnRate = 60;       // Frames between enemy spawns
enemy.speed = 1;            // Enemy movement speed
enemy.health = 2;           // Enemy health points
```

## Future Enhancements

Potential features to add:
- Power-ups (shields, rapid fire, multi-shot)
- Boss battles every 5 waves
- Different weapon types
- Leaderboard with local storage
- Sound effects and music
- More enemy types and patterns
- Shop system to upgrade ship
- Multiple difficulty levels

## Troubleshooting

### Game not responding to touch
- Ensure you're tapping directly on the control buttons
- Check that browser has touch events enabled
- Try refreshing the page

### Performance issues
- Close other browser tabs
- Reduce canvas size in the code
- Disable shadows and effects for older devices

### Not full screen
- Add to home screen on mobile (PWA)
- Use landscape orientation for larger play area
- Enable full-screen mode in browser settings

## License

This game is part of the Netlify platform starter template. Feel free to modify and use it for your projects.

## Credits

Created for Android mobile devices using HTML5 Canvas and vanilla JavaScript.
