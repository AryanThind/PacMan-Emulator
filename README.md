# Pac-Man Game

A classic Pac-Man arcade game implementation in Java, featuring maze navigation, ghost AI, power-ups, and scoring mechanics.

## Overview

This project is a fully functional Pac-Man game built from scratch using Java AWT and Swing. Players control Pac-Man through a maze, collecting pellets while avoiding ghosts. Power pellets temporarily allow Pac-Man to eat ghosts for bonus points.

## Features

- **Classic Gameplay**: Navigate through a custom maze layout using WASD controls
- **Smart Ghost AI**: Four unique ghosts with autonomous movement that roam randomly while avoiding unnecessary direction reversals
- **Power-Up System**: Consume power pellets to temporarily gain the ability to eat ghosts with a score multiplier
- **Scoring System**: 
  - Regular pellets: 10 points
  - Ghosts: 100 points with a 2x multiplier for each consecutive ghost eaten during power-up
- **Progressive Difficulty**: Ghosts are released gradually over time, increasing challenge
- **Win/Loss Conditions**: Clear all pellets to win, or lose by colliding with a ghost while unpowered

## Game Mechanics

### Controls
- `W` - Move up
- `A` - Move left
- `S` - Move down
- `D` - Move right

### Gameplay Elements
- **Pac-Man**: Yellow character controlled by the player with animated mouth movement
- **Ghosts**: Four AI-controlled enemies (Red, Pink, Cyan, Blue) that activate sequentially
- **Pellets**: Small yellow dots worth 10 points each
- **Power Pellets**: Large white dots that activate power-up mode for a limited duration

### Power-Up Mode
When Pac-Man eats a power pellet:
- Movement speed increases from 1.0 to 1.5
- Pac-Man's color changes to orange
- Ghosts become edible for 400 frames (~6.5 seconds)
- Ghost multiplier resets after power-up expires

## Technical Architecture

### Core Classes

- **`PacmanGame`**: Main game engine handling initialization, game loop, collision detection, and rendering
- **`Pacman`**: Player-controlled character with collision detection and queued directional input
- **`Ghost`**: Autonomous enemy with random pathfinding and wall-aware movement
- **`Pellet`**: Collectible items including regular and power pellet variants
- **`GameObject`**: Abstract base class for all game entities
- **`Collidable`**: Interface for pixel-level collision detection
- **`Direction`**: Enum defining cardinal directions with associated angles and movement vectors
- **`Point`**: Immutable coordinate class for position tracking

### Design Patterns Used
- **Inheritance**: GameObject hierarchy for common entity behavior
- **Interface Implementation**: Collidable for collision detection
- **Inner Classes**: ScoreCounter encapsulated within PacmanGame
- **Enum Pattern**: Direction for type-safe directional constants
- **Anonymous Classes**: KeyListener for input handling
- **Lambda Expressions**: Timer callback for game loop

## Game Constants

```java
SCREEN_WIDTH = 400 pixels
SCREEN_HEIGHT = 170 pixels
GRID_WIDTH = 20 pixels
GRID_HEIGHT = 20 pixels
PACMAN_NORMAL_SPEED = 1.0
PACMAN_POWERED_SPEED = 1.5
GHOST_SPEED = 2.0
POWER_DURATION = 400 frames
```

## How to Run

1. Ensure you have Java JDK 8 or higher installed
2. Compile all Java files in the `game` package
3. Run the `PacmanGame` class:
   ```bash
   javac game/*.java
   java game.PacmanGame
   ```

## Project Structure

```
game/
├── Collidable.java       # Collision detection interface
├── Direction.java        # Movement direction enum
├── Game.java            # Abstract game canvas base class
├── GameObject.java      # Base class for all game entities
├── Ghost.java          # Ghost enemy implementation
├── Ghosts.java         # (Reserved for future use)
├── Pacman.java         # Player character
├── PacmanGame.java     # Main game class and entry point
├── Pellet.java         # Collectible pellets
├── Point.java          # 2D coordinate class
└── Polygon.java        # Geometric utility class
```

## Future Enhancements

- Additional maze layouts
- Different ghost AI behaviors (chase, ambush, patrol)
- High score persistence
- Sound effects and music
- Fruit bonus items
- Multiple lives system

## License

This project is available for educational purposes.
