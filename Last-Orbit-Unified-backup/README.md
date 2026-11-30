# LAST ORBIT - Unified Edition

A Java Swing-based 2D space survival arcade game integrating contributions across the development team:
- **Player Module**: Spaceship movement, bounds checking, and polygon rendering.
- **Enemy Module**: Alien skull enemies with horned silhouettes and glowing eyes.
- **Bullet Module**: High-velocity laser projectiles with boundary detection.
- **Game Engine**: 50 FPS timer-driven game loop, scrolling starfield, input manager, collision detection, lives, scoring, and game state management.

---

## Game Architecture

```
Last-Orbit-Unified/
├── src/
│   ├── SpaceShooter.java      # Application entry point (JFrame setup)
│   ├── GamePanel.java         # Main game canvas, game loop, collision engine & HUD
│   ├── Player.java            # Spaceship entity, controls, and graphics
│   ├── Enemy.java             # Alien enemy entity, scaling, and graphics
│   └── Bullet.java            # Blaster projectile entity and bounds
└── README.md
```

---

## Controls

| Key | Action |
| :--- | :--- |
| **Arrow Up** ($\uparrow$) | Move ship forward |
| **Arrow Down** ($\downarrow$) | Move ship backward |
| **Arrow Left** ($\leftarrow$) | Move ship left |
| **Arrow Right** ($\rightarrow$) | Move ship right |
| **Spacebar** | Fire laser blasters (rate-limited) |
| **R** | Restart game from Game Over screen |

---

## Gameplay Mechanics

1. **Space Survival**: Pilot your spacecraft through an infinite asteroid and enemy field.
2. **Shooting & Scoring**: Shoot alien enemies with your laser blasters to score **100 points** per destroyed enemy.
3. **Lives System**: You begin with **3 lives**. Crashing into an alien enemy deducts 1 life and destroys the enemy.
4. **Game Over & Restart**: When all lives are depleted, the game transitions to the Game Over screen displaying your final score. Press **R** to instantly restart a new game session.
5. **Starfield Background**: Dynamic 150-star procedural starfield scrolling continuously in the background.

---

## Compilation and Execution

### Prerequisites
- Java Development Kit (JDK 8 or higher).

### Compiling
From the `Last-Orbit-Unified` directory:
```bash
javac src/*.java
```

### Running
```bash
java -cp src SpaceShooter
```
