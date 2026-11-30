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
import java.util.Iterator;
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
    private static final Font HUD_FONT = new Font("Monospaced", Font.BOLD, 18);
    private static final Font GAME_OVER_FONT = new Font("Monospaced", Font.BOLD, 46);
    private static final Font SCORE_FONT = new Font("Monospaced", Font.BOLD, 22);
    private static final Font RESTART_FONT = new Font("Monospaced", Font.BOLD, 20);

    // Entities
    private Player player;
    private final ArrayList<Enemy> enemies = new ArrayList<>();
    private final ArrayList<Bullet> bullets = new ArrayList<>();

    // Game loop and timers
    private Timer gameTimer;
    private int spawnCounter = 0;
    private int shootCooldown = 0;
    private final int SHOOT_DELAY = 10; // ~200ms at 20ms ticks

    // Game state
    private int score = 0;
    private int lives = 3;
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
                        upPressed = true;
                        break;
                    case KeyEvent.VK_DOWN:
                        downPressed = true;
                        break;
                    case KeyEvent.VK_LEFT:
                        leftPressed = true;
                        break;
                    case KeyEvent.VK_RIGHT:
                        rightPressed = true;
                        break;
                    case KeyEvent.VK_SPACE:
                        spacePressed = true;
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
                        upPressed = false;
                        break;
                    case KeyEvent.VK_DOWN:
                        downPressed = false;
                        break;
                    case KeyEvent.VK_LEFT:
                        leftPressed = false;
                        break;
                    case KeyEvent.VK_RIGHT:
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

        if (spacePressed && shootCooldown <= 0) {
            int bulletX = player.getX() + player.getWidth() / 2 - 2;
            int bulletY = player.getY() - 10;
            bullets.add(new Bullet(bulletX, bulletY));
            shootCooldown = SHOOT_DELAY;
        }
    }

    private void updateGame() {
        // Move stars in background even if game is over
        moveStars();

        if (gameOver) {
            repaint();
            return;
        }

        // Handle cooldown
        if (shootCooldown > 0) {
            shootCooldown--;
        }

        // Handle user input
        handleInput();

        // Update bullets
        for (Bullet bullet : bullets) {
            bullet.move();
        }
        bullets.removeIf(Bullet::isOffScreen);

        // Spawn enemies
        spawnCounter++;
        if (spawnCounter >= 40) {
            int panelWidth = getWidth() > 0 ? getWidth() : 800;
            enemies.add(new Enemy(panelWidth));
            spawnCounter = 0;
        }

        // Update enemies
        for (Enemy enemy : enemies) {
            enemy.move();
        }

        int panelHeight = getHeight() > 0 ? getHeight() : 600;
        enemies.removeIf(enemy -> enemy.getY() > panelHeight);

        // Check bullet-enemy collisions
        checkBulletEnemyCollisions();

        // Check enemy-player collisions
        checkEnemyPlayerCollisions();

        repaint();
    }

    private void checkBulletEnemyCollisions() {
        Iterator<Bullet> bulletIterator = bullets.iterator();
        while (bulletIterator.hasNext()) {
            Bullet b = bulletIterator.next();
            Rectangle bBounds = b.getBounds();

            Iterator<Enemy> enemyIterator = enemies.iterator();
            while (enemyIterator.hasNext()) {
                Enemy e = enemyIterator.next();
                if (bBounds.intersects(e.getBounds())) {
                    bulletIterator.remove();
                    enemyIterator.remove();
                    score += 100;
                    break;
                }
            }
        }
    }

    private void checkEnemyPlayerCollisions() {
        Rectangle pBounds = player.getBounds();
        Iterator<Enemy> enemyIterator = enemies.iterator();
        while (enemyIterator.hasNext()) {
            Enemy e = enemyIterator.next();
            if (pBounds.intersects(e.getBounds())) {
                enemyIterator.remove();
                lives--;
                if (lives <= 0) {
                    lives = 0;
                    gameOver = true;
                }
                break;
            }
        }
    }

    public void restartGame() {
        score = 0;
        lives = 3;
        gameOver = false;
        enemies.clear();
        bullets.clear();
        player.resetPosition(375, 500);
        shootCooldown = 0;
        spawnCounter = 0;
        upPressed = false;
        downPressed = false;
        leftPressed = false;
        rightPressed = false;
        spacePressed = false;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 1. Draw Starfield
        g.setColor(Color.WHITE);
        for (int i = 0; i < STAR_COUNT; i++) {
            g.fillOval(starX[i], starY[i], 2, 2);
        }

        // 2. Draw Bullets
        for (Bullet bullet : bullets) {
            bullet.draw(g);
        }

        // 3. Draw Enemies
        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }

        // 4. Draw Player
        player.draw(g);

        // 5. Draw HUD (Score & Lives)
        g.setFont(HUD_FONT);
        g.setColor(Color.CYAN);
        g.drawString("SCORE: " + score, 20, 30);

        g.setColor(Color.RED);
        g.drawString("LIVES: " + lives, getWidth() > 0 ? getWidth() - 120 : 680, 30);

        // 6. Draw Game Over Overlay
        if (gameOver) {
            int width = getWidth() > 0 ? getWidth() : 800;
            int height = getHeight() > 0 ? getHeight() : 600;

            // Arcade dialog box - solid colors, zero AlphaPaintPipe/MaskBlit overhead
            int boxWidth = Math.min(520, width - 40);
            int boxHeight = 220;
            int boxX = (width - boxWidth) / 2;
            int boxY = (height - boxHeight) / 2 - 20;

            // Solid black arcade box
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

            // Final Score
            g.setFont(SCORE_FONT);
            g.setColor(Color.WHITE);
            drawCenteredString(g, "FINAL SCORE: " + score, width, boxY + 115);

            // Restart Prompt
            g.setFont(RESTART_FONT);
            g.setColor(Color.YELLOW);
            drawCenteredString(g, "Press [R] to Restart", width, boxY + 175);
        }
    }

    private void drawCenteredString(Graphics g, String text, int panelWidth, int y) {
        FontMetrics metrics = g.getFontMetrics();
        int x = (panelWidth - metrics.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    // Getters for testing and engine inspection
    public Player getPlayer() {
        return player;
    }

    public ArrayList<Enemy> getEnemies() {
        return enemies;
    }

    public ArrayList<Bullet> getBullets() {
        return bullets;
    }

    public int getScore() {
        return score;
    }

    public int getLives() {
        return lives;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
