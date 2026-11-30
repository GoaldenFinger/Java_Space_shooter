import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel {

    // Number of stars in the background
    private final int STAR_COUNT = 150;
    private final int[] starX = new int[STAR_COUNT];
    private final int[] starY = new int[STAR_COUNT];
    private final Random random = new Random();

    // Cached Fonts for zero-allocation rendering
    private static final Font HUD_FONT = new Font("Monospaced", Font.BOLD, 16);
    private static final Font BADGE_FONT = new Font("Monospaced", Font.BOLD, 13);
    private static final Font INVENTORY_FONT = new Font("Monospaced", Font.BOLD, 12);
    private static final Font WARNING_FONT = new Font("Monospaced", Font.BOLD, 20);
    private static final Font GAME_OVER_FONT = new Font("Monospaced", Font.BOLD, 46);
    private static final Font SCORE_FONT = new Font("Monospaced", Font.BOLD, 22);
    private static final Font RESTART_FONT = new Font("Monospaced", Font.BOLD, 20);

    // Entities
    private Player player;
    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final ArrayList<Bullet> bullets = new ArrayList<>();
    private final ArrayList<EnemyBullet> enemyBullets = new ArrayList<>();
    private final ArrayList<PowerUp> droppedPowerUps = new ArrayList<>();

    // Mid-Boss (Feature 3)
    private MidBoss activeBoss = null;
    private int nextBossMilestone = 5000;
    private int bossWarningTimer = 0;

    // Game loop and timers
    private Timer gameTimer;
    private int spawnCounter = 0;

    // Automatic Shooting (Feature 2)
    public static final int BASE_SHOOT_DELAY = 14;  // ~280ms
    public static final int RAPID_SHOOT_DELAY = 5;   // ~100ms
    private int autoShootCooldown = 0;

    // Hearts / Lives Configuration (Feature 1)
    public static final int INITIAL_HEARTS = 3;
    public static final int MAX_HEARTS = 5;
    private int lives = INITIAL_HEARTS;

    // Progressive Difficulty & High Score (Feature 3)
    private int score = 0;
    private int highScore = HighScoreManager.loadHighScore();
    private int difficultyLevel = 1;

    // Power-Up System (Feature 6)
    private int laserTicks = 0;
    private int rapidFireTicks = 0;
    private int pierceTicks = 0;
    private int tripleShotTicks = 0;
    private int shieldTicks = 0;

    // Continuous Laser Beam System (Feature 1)
    public static final int LASER_BOSS_COOLDOWN = 6;  // ~120ms between ticks for bosses
    public static final int LASER_ENEMY_COOLDOWN = 4; // ~80ms between ticks for regular enemies
    private final Map<Object, Integer> laserDamageCooldowns = new HashMap<>();

    // Power-Up 5-Slot Inventory (Feature 6)
    public static final int INVENTORY_SIZE = 5;
    private final PowerUpType[] inventory = new PowerUpType[INVENTORY_SIZE];

    // Notification / Visual feedback
    private String notificationMessage = "";
    private int notificationTimer = 0;

    // Game state
    private boolean gameOver = false;

    // Input state
    private boolean upPressed = false;
    private boolean downPressed = false;
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean spacePressed = false;

    public GamePanel() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(Color.BLACK);
        setDoubleBuffered(true);
        setFocusable(true);
        player = new Player(375, 500);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                        upPressed = true;
                        break;
                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        downPressed = true;
                        break;
                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_A:
                        leftPressed = true;
                        break;
                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        rightPressed = true;
                        break;
                    case KeyEvent.VK_SPACE:
                        spacePressed = true;
                        break;
                    case KeyEvent.VK_1:
                    case KeyEvent.VK_NUMPAD1:
                        activateInventorySlot(0);
                        break;
                    case KeyEvent.VK_2:
                    case KeyEvent.VK_NUMPAD2:
                        activateInventorySlot(1);
                        break;
                    case KeyEvent.VK_3:
                    case KeyEvent.VK_NUMPAD3:
                        activateInventorySlot(2);
                        break;
                    case KeyEvent.VK_4:
                    case KeyEvent.VK_NUMPAD4:
                        activateInventorySlot(3);
                        break;
                    case KeyEvent.VK_5:
                    case KeyEvent.VK_NUMPAD5:
                        activateInventorySlot(4);
                        break;
                    case KeyEvent.VK_R:
                        if (gameOver) {
                            restartGame();
                        }
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                        upPressed = false;
                        break;
                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        downPressed = false;
                        break;
                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_A:
                        leftPressed = false;
                        break;
                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        rightPressed = false;
                        break;
                    case KeyEvent.VK_SPACE:
                        spacePressed = false;
                        break;
                }
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                initializeStarPositions();
            }
        });

        // Initialize stars with default bounds in case resize hasn't fired yet
        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = random.nextInt(800);
            starY[i] = random.nextInt(600);
        }

        startGameLoop();
    }

    private void startGameLoop() {
        gameTimer = new Timer(20, e -> updateGame());
        gameTimer.setCoalesce(true);
        gameTimer.start();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (gameTimer != null && !gameTimer.isRunning()) {
            gameTimer.start();
        }
        requestFocusInWindow();
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }
    }

    private void initializeStarPositions() {
        int panelWidth = getWidth();
        int panelHeight = getHeight();

        if (panelWidth <= 0 || panelHeight <= 0) {
            return;
        }

        for (int i = 0; i < STAR_COUNT; i++) {
            starX[i] = random.nextInt(panelWidth);
            starY[i] = random.nextInt(panelHeight);
        }

        repaint();
    }

    private void moveStars() {
        int width = getWidth() > 0 ? getWidth() : 800;
        int height = getHeight() > 0 ? getHeight() : 600;

        for (int i = 0; i < STAR_COUNT; i++) {
            starY[i] += 1;
            if (starY[i] > height) {
                starY[i] = 0;
                starX[i] = random.nextInt(width);
            }
        }
    }

    private void handleInput() {
        if (gameOver) {
            return;
        }

        int panelWidth = getWidth() > 0 ? getWidth() : 800;
        int panelHeight = getHeight() > 0 ? getHeight() : 600;

        if (upPressed) {
            player.moveUp();
        }
        if (downPressed) {
            player.moveDown(panelHeight);
        }
        if (leftPressed) {
            player.moveLeft();
        }
        if (rightPressed) {
            player.moveRight(panelWidth);
        }

        // Manual spacebar fire support (automatic shooting also fires continuously)
        if (spacePressed && autoShootCooldown <= 0) {
            firePlayerWeapons();
            autoShootCooldown = (rapidFireTicks > 0) ? RAPID_SHOOT_DELAY : BASE_SHOOT_DELAY;
        }
    }

    // Automatic Shooting Weapon Dispatcher (Feature 2 & Feature 6)
    public void firePlayerWeapons() {
        int currentBulletSpeed = Math.min(22, 10 + (difficultyLevel - 1));
        int bulletX = player.getX() + player.getWidth() / 2;
        int bulletY = player.getY() - 10;

        boolean hasLaser = laserTicks > 0;
        boolean hasTriple = tripleShotTicks > 0;
        boolean hasPierce = pierceTicks > 0;

        if (hasLaser) {
            // Feature 1: True Continuous Laser Beam is active from ship to top of screen.
            // Ordinary central bullets are replaced by the continuous beam.
            if (hasTriple) {
                // Side angled projectiles can still fire alongside the central beam
                bullets.add(new Bullet(bulletX - 6, bulletY, -currentBulletSpeed * 0.28, -currentBulletSpeed * 0.96, currentBulletSpeed, hasPierce, false));
                bullets.add(new Bullet(bulletX + 2, bulletY, currentBulletSpeed * 0.28, -currentBulletSpeed * 0.96, currentBulletSpeed, hasPierce, false));
            }
            return;
        }

        if (hasTriple) {
            // Triple Shot: 3 projectiles at spread angles (-15 deg, 0 deg, +15 deg)
            bullets.add(new Bullet(bulletX - 2, bulletY, 0, -currentBulletSpeed, currentBulletSpeed, hasPierce, false));
            bullets.add(new Bullet(bulletX - 3, bulletY, -currentBulletSpeed * 0.28, -currentBulletSpeed * 0.96, currentBulletSpeed, hasPierce, false));
            bullets.add(new Bullet(bulletX + 1, bulletY, currentBulletSpeed * 0.28, -currentBulletSpeed * 0.96, currentBulletSpeed, hasPierce, false));
        } else {
            // Single Forward Projectile (Normal or Piercing)
            bullets.add(new Bullet(bulletX - 2, bulletY, 0, -currentBulletSpeed, currentBulletSpeed, hasPierce, false));
        }
    }

    // Power-up Inventory Slot Activation (Feature 6)
    public boolean activateInventorySlot(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= INVENTORY_SIZE) {
            return false;
        }
        PowerUpType type = inventory[slotIndex];
        if (type == null) {
            return false;
        }

        switch (type) {
            case LASER:
                laserTicks = type.getDurationTicks();
                showNotification("LASER BEAM ACTIVATED (8s)!");
                break;
            case RAPID_FIRE:
                rapidFireTicks = type.getDurationTicks();
                showNotification("RAPID FIRE ACTIVATED (8s)!");
                break;
            case PIERCE_THROUGH:
                pierceTicks = type.getDurationTicks();
                showNotification("PIERCE THROUGH ACTIVATED (8s)!");
                break;
            case TRIPLE_SHOT:
                tripleShotTicks = type.getDurationTicks();
                showNotification("TRIPLE SPREAD ACTIVATED (8s)!");
                break;
            case TEMPORARY_SHIELD:
                shieldTicks = type.getDurationTicks();
                player.setShieldActive(true);
                showNotification("ENERGY SHIELD ACTIVATED (6s)!");
                break;
            case REVIVE:
                if (lives < MAX_HEARTS) {
                    lives++;
                    showNotification("HEART RESTORED (+1♥)!");
                } else {
                    showNotification("MAX HEARTS ALREADY AT 5!");
                }
                break;
        }

        // Empty the activated inventory slot
        inventory[slotIndex] = null;
        return true;
    }

    public int getFirstOpenSlot() {
        for (int i = 0; i < INVENTORY_SIZE; i++) {
            if (inventory[i] == null) {
                return i;
            }
        }
        return -1;
    }

    public void showNotification(String msg) {
        this.notificationMessage = msg;
        this.notificationTimer = 70; // ~1.4 seconds
    }

    private void updateGame() {
        // Starfield always moves in background
        moveStars();

        if (gameOver) {
            repaint();
            return;
        }

        // Update player animation / invulnerability
        player.update();

        // Update active power-up timers
        if (laserTicks > 0) laserTicks--;
        if (rapidFireTicks > 0) rapidFireTicks--;
        if (pierceTicks > 0) pierceTicks--;
        if (tripleShotTicks > 0) tripleShotTicks--;
        if (shieldTicks > 0) {
            shieldTicks--;
            if (shieldTicks == 0) {
                player.setShieldActive(false);
            }
        }
        if (notificationTimer > 0) {
            notificationTimer--;
        }
        if (bossWarningTimer > 0) {
            bossWarningTimer--;
        }

        // Decrement active laser damage cooldowns (Feature 1)
        if (!laserDamageCooldowns.isEmpty()) {
            Iterator<Map.Entry<Object, Integer>> cdIter = laserDamageCooldowns.entrySet().iterator();
            while (cdIter.hasNext()) {
                Map.Entry<Object, Integer> entry = cdIter.next();
                int rem = entry.getValue() - 1;
                if (rem <= 0) {
                    cdIter.remove();
                } else {
                    entry.setValue(rem);
                }
            }
        }

        // Cumulative Difficulty Progression every 1000 points
        difficultyLevel = (score / 1000) + 1;
        double currentEnemySpeed = Math.min(8.5, 3.0 + (difficultyLevel - 1) * 0.45);
        int spawnInterval = Math.max(16, 40 - (difficultyLevel - 1) * 2);

        int panelWidth = getWidth() > 0 ? getWidth() : 800;
        int panelHeight = getHeight() > 0 ? getHeight() : 600;

        // Feature 3: Mid-Boss Milestone Check (every 5000 points)
        if (activeBoss == null && score >= nextBossMilestone) {
            int stage = nextBossMilestone / 5000;
            activeBoss = new MidBoss(stage, panelWidth);
            nextBossMilestone += 5000; // Next milestone threshold (never skipped)
            bossWarningTimer = 100;    // ~2 seconds of prominent warning
            showNotification("! ! ! WARNING: ALIEN BATTLESHIP INCOMING ! ! !");
        }

        // Automatic continuous shooting (Feature 2)
        autoShootCooldown--;
        if (autoShootCooldown <= 0) {
            firePlayerWeapons();
            autoShootCooldown = (rapidFireTicks > 0) ? RAPID_SHOOT_DELAY : BASE_SHOOT_DELAY;
        }

        // Handle user input
        handleInput();

        // Update player bullets
        for (Bullet bullet : bullets) {
            bullet.move();
        }
        bullets.removeIf(Bullet::isOffScreen);

        // Regular enemy spawning is paused during active boss fight (Boss requirement 13)
        if (activeBoss == null) {
            spawnCounter++;
            if (spawnCounter >= spawnInterval) {
                Enemy newEnemy = new Enemy(panelWidth);
                newEnemy.setSpeed(currentEnemySpeed);
                enemies.add(newEnemy);
                spawnCounter = 0;
            }
        }

        // Update regular enemies (horizontal movement >= 5000 pts; shooting >= 10000 pts)
        for (Enemy enemy : enemies) {
            enemy.move(score, panelWidth);

            EnemyBullet eb = enemy.updateShooting(score, player.getX() + player.getWidth() / 2.0, player.getY() + player.getHeight() / 2.0);
            if (eb != null) {
                enemyBullets.add(eb);
            }
        }
        enemies.removeIf(enemy -> enemy.getY() > panelHeight);

        // Update Mid-Boss (Movement, Projectile Attacks, Hull Collisions)
        if (activeBoss != null) {
            activeBoss.move(panelWidth);

            List<EnemyBullet> bossShots = activeBoss.updateAttacks(
                player.getX() + player.getWidth() / 2.0,
                player.getY() + player.getHeight() / 2.0
            );
            if (!bossShots.isEmpty()) {
                enemyBullets.addAll(bossShots);
            }

            // Boss hull vs Player collision
            if (activeBoss.getBounds().intersects(player.getBounds())) {
                if (player.isShieldActive()) {
                    showNotification("SHIELD DEFLECTED BATTLESHIP IMPACT!");
                } else if (player.getInvulnerableTicks() <= 0) {
                    lives--;
                    // Feature 2: 1.4s (70 ticks) after 5000 points, else 0.7s (35 ticks)
                    int invulnDuration = (score >= 5000) ? 70 : 35;
                    player.triggerDamageInvulnerability(invulnDuration);
                    showNotification("BATTLESHIP IMPACT (-1♥)!");

                    if (lives <= 0) {
                        lives = 0;
                        gameOver = true;
                    }
                }
            }
        }

        // Update enemy bullets (regular + boss projectiles)
        for (EnemyBullet eb : enemyBullets) {
            eb.move();
        }
        enemyBullets.removeIf(EnemyBullet::isOffScreen);

        // Update dropped power-ups and collection (Feature 6)
        Iterator<PowerUp> pIterator = droppedPowerUps.iterator();
        while (pIterator.hasNext()) {
            PowerUp p = pIterator.next();
            p.move();
            if (p.isOffScreen()) {
                pIterator.remove();
                continue;
            }
            if (p.getBounds().intersects(player.getBounds())) {
                int openSlot = getFirstOpenSlot();
                if (openSlot != -1) {
                    inventory[openSlot] = p.getType();
                    pIterator.remove();
                    showNotification("OBTAINED: " + p.getType().getCode() + " [PRESS " + (openSlot + 1) + "]");
                }
            }
        }

        // Feature 1: True Continuous Laser Beam Collisions (sustained damage + cooldowns)
        updateLaserBeamCollisions();

        // Check bullet-enemy collisions (Feature 1: Pierce Through fix)
        checkBulletEnemyCollisions();

        // Check player bullets vs Mid-Boss
        checkBulletBossCollisions();

        // Check enemy-player collisions (Feature 2: Extended invulnerability)
        checkEnemyPlayerCollisions();

        // Check enemy bullet-player collisions (Feature 2: Extended invulnerability)
        checkEnemyBulletPlayerCollisions();

        repaint();
    }

    // Score tracking helper to ensure persistent high score updates immediately
    public void addScore(int points) {
        this.score += points;
        this.difficultyLevel = (this.score / 1000) + 1;
        if (this.score > this.highScore) {
            this.highScore = this.score;
            HighScoreManager.saveHighScore(this.highScore);
        }
    }

    // Shared boss defeat handler for bullet hits and laser beam damage
    private void handleBossDefeat() {
        if (activeBoss == null) {
            return;
        }
        int reward = activeBoss.getScoreReward();
        addScore(reward);
        showNotification(activeBoss.getName() + " DESTROYED! +" + reward + " PTS");

        // Special guaranteed power-up drops from boss
        droppedPowerUps.add(new PowerUp(activeBoss.getX() + 30, activeBoss.getY() + 30, PowerUpType.REVIVE));
        droppedPowerUps.add(new PowerUp(activeBoss.getX() + activeBoss.getWidth() - 50, activeBoss.getY() + 30,
            PowerUpType.values()[random.nextInt(PowerUpType.values().length)]));

        activeBoss = null;
    }

    // Feature 1: True Continuous Laser Beam Collision & Sustained Damage System
    private void updateLaserBeamCollisions() {
        if (laserTicks <= 0) {
            return;
        }

        Rectangle beamBounds = getLaserBeamBounds();

        // 1. Continuous damage against regular enemies
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy e = enemyIterator.next();
            if (beamBounds.intersects(e.getBounds())) {
                if (laserDamageCooldowns.containsKey(e)) {
                    continue;
                }
                laserDamageCooldowns.put(e, LASER_ENEMY_COOLDOWN);

                enemyIterator.remove();
                addScore(100);

                // 25% Balanced Power-Up drop probability
                if (random.nextDouble() < 0.25) {
                    PowerUpType dropType = PowerUpType.values()[random.nextInt(PowerUpType.values().length)];
                    droppedPowerUps.add(new PowerUp(e.getX() + 6, e.getY(), dropType));
                }
            }
        }

        // 2. Continuous sustained damage against Mid-Boss
        if (activeBoss != null && beamBounds.intersects(activeBoss.getBounds())) {
            if (!laserDamageCooldowns.containsKey(activeBoss)) {
                // Piercing synergy adds extra sustained damage
                int damage = (pierceTicks > 0) ? 2 : 1;
                activeBoss.takeDamage(damage);
                laserDamageCooldowns.put(activeBoss, LASER_BOSS_COOLDOWN);

                if (activeBoss.isDefeated()) {
                    handleBossDefeat();
                }
            }
        }
    }

    // Feature 1: Robust Piercing & Projectile Collision System
    private void checkBulletEnemyCollisions() {
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet b = bulletIterator.next();
            Rectangle bBounds = b.getBounds();

            Iterator<Enemy> enemyIterator = enemies.iterator();
            while (enemyIterator.hasNext()) {
                Enemy e = enemyIterator.next();
                if (bBounds.intersects(e.getBounds())) {
                    if (b.hasHit(e)) {
                        continue; // Piercing bullet already hit this enemy
                    }
                    b.recordHit(e);

                    // Destroy enemy
                    enemyIterator.remove();
                    addScore(100);

                    // 25% Balanced Power-Up drop probability
                    if (random.nextDouble() < 0.25) {
                        PowerUpType dropType = PowerUpType.values()[random.nextInt(PowerUpType.values().length)];
                        droppedPowerUps.add(new PowerUp(e.getX() + 6, e.getY(), dropType));
                    }

                    // Remove bullet unless it is piercing/laser
                    if (!b.isPiercing()) {
                        bulletIterator.remove();
                        break;
                    }
                    // Piercing bullet continues on its trajectory across frames!
                }
            }
        }
    }

    // Player Bullets vs Mid-Boss Collision Detection (Boss requirements 7 & 8)
    private void checkBulletBossCollisions() {
        if (activeBoss == null) {
            return;
        }

        Rectangle bossBounds = activeBoss.getBounds();
        Iterator<Bullet> bulletIterator = bullets.iterator();

        while (bulletIterator.hasNext()) {
            Bullet b = bulletIterator.next();
            if (bossBounds.intersects(b.getBounds())) {
                if (b.hasHit(activeBoss)) {
                    // Piercing bullets can damage a boss only ONCE per projectile!
                    continue;
                }
                b.recordHit(activeBoss);

                int damage = b.isLaser() ? 3 : 1;
                activeBoss.takeDamage(damage);

                // Normal bullets are consumed on impact
                if (!b.isPiercing()) {
                    bulletIterator.remove();
                }

                if (activeBoss.isDefeated()) {
                    handleBossDefeat();
                    break;
                }
            }
        }
    }

    // Feature 2: Player Damage Reduction & Post-Hit Invulnerability (1.4s at >= 5000 pts)
    private void checkEnemyPlayerCollisions() {
        Rectangle pBounds = player.getBounds();
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy e = enemyIterator.next();
            if (pBounds.intersects(e.getBounds())) {
                enemyIterator.remove();

                // Temporary Shield blocks all collision damage
                if (player.isShieldActive()) {
                    showNotification("SHIELD DEFLECTED IMPACT!");
                    continue;
                }

                // Invulnerability window check
                if (player.getInvulnerableTicks() > 0) {
                    continue;
                }

                // Lose one heart
                lives--;
                // Feature 2: 1.4s (70 ticks) after 5000 points, else 0.7s (35 ticks)
                int invulnDuration = (score >= 5000) ? 70 : 35;
                player.triggerDamageInvulnerability(invulnDuration);
                showNotification("HULL COMPROMISED (-1♥)!");

                if (lives <= 0) {
                    lives = 0;
                    gameOver = true;
                }
                break;
            }
        }
    }

    // Feature 2: Player Damage Reduction from Enemy/Boss Projectiles
    private void checkEnemyBulletPlayerCollisions() {
        Rectangle pBounds = player.getBounds();
        Iterator<EnemyBullet> ebIterator = enemyBullets.iterator();
        while (ebIterator.hasNext()) {
            EnemyBullet eb = ebIterator.next();
            if (pBounds.intersects(eb.getBounds())) {
                ebIterator.remove();

                // Shield blocks enemy projectiles
                if (player.isShieldActive()) {
                    showNotification("SHIELD BLOCKED PROJECTILE!");
                    continue;
                }

                if (player.getInvulnerableTicks() > 0) {
                    continue;
                }

                // Lose one heart
                lives--;
                // Feature 2: 1.4s (70 ticks) after 5000 points, else 0.7s (35 ticks)
                int invulnDuration = (score >= 5000) ? 70 : 35;
                player.triggerDamageInvulnerability(invulnDuration);
                showNotification("PROJECTILE HIT (-1♥)!");

                if (lives <= 0) {
                    lives = 0;
                    gameOver = true;
                }
            }
        }
    }

    public void restartGame() {
        score = 0;
        difficultyLevel = 1;
        lives = INITIAL_HEARTS;
        gameOver = false;

        // Reset Mid-Boss state (Boss requirement 14 & 15)
        activeBoss = null;
        nextBossMilestone = 5000;
        bossWarningTimer = 0;

        enemies.clear();
        bullets.clear();
        enemyBullets.clear();
        droppedPowerUps.clear();
        laserDamageCooldowns.clear();

        for (int i = 0; i < INVENTORY_SIZE; i++) {
            inventory[i] = null;
        }

        laserTicks = 0;
        rapidFireTicks = 0;
        pierceTicks = 0;
        tripleShotTicks = 0;
        shieldTicks = 0;

        player.resetPosition(375, 500);
        autoShootCooldown = 0;
        spawnCounter = 0;
        notificationTimer = 0;
        notificationMessage = "";

        upPressed = false;
        downPressed = false;
        leftPressed = false;
        rightPressed = false;
        spacePressed = false;

        repaint();
    }

    // Feature 1: Clean Vector Heart Drawing
    private void drawHeart(Graphics g, int x, int y, int size, boolean filled) {
        int r = size / 2;
        if (filled) {
            g.setColor(new Color(255, 45, 65));
            g.fillOval(x, y, r, r);
            g.fillOval(x + r, y, r, r);
            int[] tx = { x, x + size, x + r };
            int[] ty = { y + r / 2, y + r / 2, y + size };
            g.fillPolygon(tx, ty, 3);

            // Shading highlight
            g.setColor(new Color(255, 170, 180));
            g.fillOval(x + 2, y + 2, r / 3, r / 3);
        } else {
            g.setColor(new Color(75, 80, 95));
            g.drawOval(x, y, r, r);
            g.drawOval(x + r, y, r, r);
            int[] tx = { x, x + size, x + r };
            int[] ty = { y + r / 2, y + r / 2, y + size };
            g.drawPolygon(tx, ty, 3);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int panelWidth = getWidth() > 0 ? getWidth() : 800;
        int panelHeight = getHeight() > 0 ? getHeight() : 600;

        // 1. Draw Starfield
        g.setColor(Color.WHITE);
        for (int i = 0; i < STAR_COUNT; i++) {
            g.fillOval(starX[i], starY[i], 2, 2);
        }

        // 2. Draw Dropped Power-Ups (Feature 6)
        for (PowerUp pu : droppedPowerUps) {
            pu.draw(g);
        }

        // 3. Draw Player Bullets
        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        // 4. Draw Enemy Bullets (Regular + Boss)
        for (EnemyBullet eb : enemyBullets) {
            eb.draw(g);
        }

        // 5. Draw Enemies
        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }

        // 6. Draw Mid-Boss (if active)
        if (activeBoss != null) {
            activeBoss.draw(g);
            activeBoss.drawHealthBar(g, panelWidth);
        }

        // 6.5. Draw True Continuous Laser Beam (Feature 1)
        if (laserTicks > 0) {
            drawContinuousLaserBeam(g);
        }

        // 7. Draw Player (with Shield & Damage Flash)
        player.draw(g);

        // 8. Draw HUD: Score, High Score, and Difficulty Level (Feature 3)
        g.setFont(HUD_FONT);
        g.setColor(Color.CYAN);
        g.drawString("SCORE: " + score, 20, 30);

        g.setColor(new Color(255, 215, 0));
        g.drawString("HIGH: " + highScore, 175, 30);

        g.setColor(new Color(255, 200, 50));
        g.drawString("LEVEL: " + difficultyLevel, 335, 30);

        // 9. Draw Hearts (Feature 1: Upper-Right Corner, max 5 hearts)
        int heartStartX = panelWidth - 145;
        for (int i = 0; i < MAX_HEARTS; i++) {
            drawHeart(g, heartStartX + (i * 24), 16, 18, i < lives);
        }

        // 10. Boss Warning Display (Feature 3)
        if (bossWarningTimer > 0) {
            g.setFont(WARNING_FONT);
            g.setColor((bossWarningTimer % 10 < 5) ? Color.RED : Color.YELLOW);
            String warn = "! ! ! BOSS WARNING: BATTLESHIP APPROACHING ! ! !";
            drawCenteredString(g, warn, panelWidth, 80);
        }

        // 11. Draw Active Power-Up Timers & Status Badges
        int badgeX = 20;
        int badgeY = 54;
        g.setFont(BADGE_FONT);

        if (laserTicks > 0) {
            drawBadge(g, "LASER: " + formatTicks(laserTicks), PowerUpType.LASER.getColor(), badgeX, badgeY);
            badgeX += 115;
        }
        if (rapidFireTicks > 0) {
            drawBadge(g, "RAPID: " + formatTicks(rapidFireTicks), PowerUpType.RAPID_FIRE.getColor(), badgeX, badgeY);
            badgeX += 115;
        }
        if (pierceTicks > 0) {
            drawBadge(g, "PIERCE: " + formatTicks(pierceTicks), PowerUpType.PIERCE_THROUGH.getColor(), badgeX, badgeY);
            badgeX += 115;
        }
        if (tripleShotTicks > 0) {
            drawBadge(g, "TRIPLE: " + formatTicks(tripleShotTicks), PowerUpType.TRIPLE_SHOT.getColor(), badgeX, badgeY);
            badgeX += 115;
        }
        if (shieldTicks > 0) {
            drawBadge(g, "SHIELD: " + formatTicks(shieldTicks), PowerUpType.TEMPORARY_SHIELD.getColor(), badgeX, badgeY);
            badgeX += 115;
        }

        // Notification Message Display (Feature 8)
        if (notificationTimer > 0 && bossWarningTimer <= 0) {
            g.setFont(BADGE_FONT);
            g.setColor(Color.YELLOW);
            FontMetrics fm = g.getFontMetrics();
            int nx = (panelWidth - fm.stringWidth(notificationMessage)) / 2;
            g.drawString(notificationMessage, nx, (activeBoss != null) ? 80 : 54);
        }

        // 12. Draw 5-Slot Power-Up Inventory at Bottom Center (Feature 6)
        int slotWidth = 74;
        int slotHeight = 36;
        int totalInvWidth = INVENTORY_SIZE * slotWidth + (INVENTORY_SIZE - 1) * 8;
        int invStartX = (panelWidth - totalInvWidth) / 2;
        int invY = panelHeight - 48;

        for (int i = 0; i < INVENTORY_SIZE; i++) {
            int sx = invStartX + i * (slotWidth + 8);
            PowerUpType item = inventory[i];

            // Slot Background
            g.setColor(new Color(20, 24, 34));
            g.fillRect(sx, invY, slotWidth, slotHeight);

            // Slot Border (Highlighted if occupied)
            if (item != null) {
                g.setColor(item.getColor());
                g.drawRect(sx, invY, slotWidth, slotHeight);
                g.drawRect(sx + 1, invY + 1, slotWidth - 2, slotHeight - 2);

                // Slot Key & Item label
                g.setFont(INVENTORY_FONT);
                g.setColor(Color.WHITE);
                g.drawString("[" + (i + 1) + "]", sx + 4, invY + 14);

                g.setColor(item.getColor());
                g.drawString(item.getCode(), sx + 25, invY + 14);

                g.setColor(Color.LIGHT_GRAY);
                g.setFont(new Font("Monospaced", Font.PLAIN, 10));
                g.drawString("READY", sx + 22, invY + 28);
            } else {
                g.setColor(new Color(50, 55, 70));
                g.drawRect(sx, invY, slotWidth, slotHeight);

                g.setFont(INVENTORY_FONT);
                g.setColor(new Color(100, 105, 120));
                g.drawString("[" + (i + 1) + "]", sx + 4, invY + 14);
                g.drawString("EMPTY", sx + 28, invY + 22);
            }
        }

        // 13. Draw Game Over Screen
        if (gameOver) {
            int width = panelWidth;
            int height = panelHeight;

            int boxWidth = Math.min(540, width - 40);
            int boxHeight = 240;
            int boxX = (width - boxWidth) / 2;
            int boxY = (height - boxHeight) / 2 - 20;

            // Solid black arcade box (zero MaskBlit overhead)
            g.setColor(Color.BLACK);
            g.fillRect(boxX, boxY, boxWidth, boxHeight);

            // Double red arcade border
            g.setColor(Color.RED);
            g.drawRect(boxX, boxY, boxWidth, boxHeight);
            g.drawRect(boxX + 2, boxY + 2, boxWidth - 4, boxHeight - 4);

            // Game Over Banner
            g.setFont(GAME_OVER_FONT);
            g.setColor(Color.RED);
            drawCenteredString(g, "GAME OVER", width, boxY + 58);

            // Final Score & High Score (Feature 3)
            g.setFont(SCORE_FONT);
            g.setColor(Color.WHITE);
            drawCenteredString(g, "FINAL SCORE: " + score + "   HIGH SCORE: " + highScore, width, boxY + 115);

            // Restart Prompt
            g.setFont(RESTART_FONT);
            g.setColor(Color.YELLOW);
            drawCenteredString(g, "Press [R] to Restart", width, boxY + 175);
        }
    }

    // Feature 1: True Continuous Laser Beam Drawing (Efficient Vector Rendering)
    private void drawContinuousLaserBeam(Graphics g) {
        int beamWidth = (tripleShotTicks > 0) ? 28 : 16;
        int beamX = player.getX() + player.getWidth() / 2 - beamWidth / 2;
        int beamH = Math.max(0, player.getY() + 4);

        // Pulse width slightly for animated plasma look without expensive alpha blending
        int pulse = (laserTicks % 4 < 2) ? 1 : 0;

        // Outer glowing effect (Layer 1)
        g.setColor(new Color(0, 160, 255));
        g.fillRect(beamX - 4 - pulse, 0, beamWidth + 8 + (pulse * 2), beamH);

        // Mid glow (Layer 2)
        g.setColor(new Color(0, 220, 255));
        g.fillRect(beamX - 1, 0, beamWidth + 2, beamH);

        // Bright cyan inner core (Layer 3)
        g.setColor(new Color(180, 255, 255));
        g.fillRect(beamX + 2, 0, Math.max(2, beamWidth - 4), beamH);

        // Intense white center filament (Layer 4)
        g.setColor(Color.WHITE);
        int filamentWidth = Math.max(2, beamWidth / 4);
        int filamentX = player.getX() + player.getWidth() / 2 - filamentWidth / 2;
        g.fillRect(filamentX, 0, filamentWidth, beamH);

        // Spaceship muzzle flare / emitter corona
        g.setColor(new Color(0, 220, 255));
        g.fillOval(beamX - 6, player.getY() - 6, beamWidth + 12, 14);
        g.setColor(Color.WHITE);
        g.fillOval(beamX - 2, player.getY() - 3, beamWidth + 4, 8);
    }

    private void drawBadge(Graphics g, String text, Color c, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 12;
        int h = 18;

        g.setColor(new Color(25, 30, 42));
        g.fillRoundRect(x, y - 13, w, h, 6, 6);
        g.setColor(c);
        g.drawRoundRect(x, y - 13, w, h, 6, 6);
        g.drawString(text, x + 6, y);
    }

    private String formatTicks(int ticks) {
        double seconds = ticks / 50.0;
        return String.format("%.1fs", seconds);
    }

    private void drawCenteredString(Graphics g, String text, int panelWidth, int y) {
        FontMetrics metrics = g.getFontMetrics();
        int x = (panelWidth - metrics.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    // Getters and helper methods for testing and game engine verification
    public Player getPlayer() {
        return player;
    }

    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    public ArrayList<Bullet> getBullets() {
        return bullets;
    }

    public ArrayList<EnemyBullet> getEnemyBullets() {
        return enemyBullets;
    }

    public ArrayList<PowerUp> getDroppedPowerUps() {
        return droppedPowerUps;
    }

    public PowerUpType[] getInventory() {
        return inventory;
    }

    public MidBoss getActiveBoss() {
        return activeBoss;
    }

    public void setActiveBoss(MidBoss boss) {
        this.activeBoss = boss;
    }

    public int getNextBossMilestone() {
        return nextBossMilestone;
    }

    public void setNextBossMilestone(int milestone) {
        this.nextBossMilestone = milestone;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
        this.difficultyLevel = (score / 1000) + 1;
        if (this.score > this.highScore) {
            this.highScore = this.score;
            HighScoreManager.saveHighScore(this.highScore);
        }
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int hs) {
        this.highScore = hs;
        HighScoreManager.saveHighScore(hs);
    }

    public boolean isLaserBeamActive() {
        return laserTicks > 0;
    }

    public Rectangle getLaserBeamBounds() {
        int beamWidth = (tripleShotTicks > 0) ? 28 : 16;
        int beamX = player.getX() + player.getWidth() / 2 - beamWidth / 2;
        int beamH = Math.max(0, player.getY());
        return new Rectangle(beamX, 0, beamWidth, beamH);
    }

    public Map<Object, Integer> getLaserDamageCooldowns() {
        return laserDamageCooldowns;
    }

    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = Math.min(MAX_HEARTS, Math.max(0, lives));
        if (this.lives == 0) {
            this.gameOver = true;
        }
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public int getLaserTicks() {
        return laserTicks;
    }

    public void setLaserTicks(int ticks) {
        this.laserTicks = ticks;
    }

    public int getRapidFireTicks() {
        return rapidFireTicks;
    }

    public void setRapidFireTicks(int ticks) {
        this.rapidFireTicks = ticks;
    }

    public int getPierceTicks() {
        return pierceTicks;
    }

    public void setPierceTicks(int ticks) {
        this.pierceTicks = ticks;
    }

    public int getTripleShotTicks() {
        return tripleShotTicks;
    }

    public void setTripleShotTicks(int ticks) {
        this.tripleShotTicks = ticks;
    }

    public int getShieldTicks() {
        return shieldTicks;
    }

    public void setShieldTicks(int ticks) {
        this.shieldTicks = ticks;
        player.setShieldActive(ticks > 0);
    }

    public int getAutoShootCooldown() {
        return autoShootCooldown;
    }

    public void setAutoShootCooldown(int cooldown) {
        this.autoShootCooldown = cooldown;
    }

    public int getBossWarningTimer() {
        return bossWarningTimer;
    }
}
