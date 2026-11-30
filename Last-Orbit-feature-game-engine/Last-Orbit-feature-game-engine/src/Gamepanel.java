import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class Gamepanel extends JPanel {

    // Number of stars in the background
    private final int STAR_COUNT = 150;
    private ArrayList<Enemy> enemies = new ArrayList<>();
    private int spawnCounter = 0;
    private Timer gameTimer;
    //(this line for player )
    private player player;
    private boolean upPressed = false;
    private boolean downPressed = false;
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean spacePressed = false;

    // Store the position of every star
    private int[] starX = new int[STAR_COUNT];
    private int[] starY = new int[STAR_COUNT];

    // Generate random star positions
    private Random random = new Random();

    // Constructor
    public Gamepanel() {
        setBackground(Color.BLACK);
        setFocusable(true);
        player=new player();
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // Handle key press events here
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
        initializeStars();
    }

    // Draw the background and stars
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.setColor(Color.WHITE);

        for (int i = 0; i < STAR_COUNT; i++) {
            g.fillOval(starX[i], starY[i], 2, 2);
        }
        for (Enemy enemy : enemies) {
            enemy.draw(g);
        }
        player.draw(g);
    }

    // Set the initial positions of the stars
    private void initializeStars() {

        gameTimer = new Timer(20, e -> updateGame());
        gameTimer.start();
    }


    // Move stars down the screen
    private void moveStars() {
        for (int i = 0; i < STAR_COUNT; i++) {
            starY[i] += 1; // Move star down by 1 pixel
            // If a star leaves the bottom, move it to the top
            if (starY[i] > getHeight()) {
                starY[i] = 0;
                starX[i] = random.nextInt(
                    Math.max(1, getWidth())
                );
            }
        }
    }

    // Main game update loop
    private void updateGame() {
        // Handle user input
        handleInput();

        // Move background stars
        moveStars();

        // Move all enemies
        for (Enemy enemy : enemies) {
            enemy.move();
        }

        // Spawn enemies
        spawnCounter++;

        if (spawnCounter >= 40) {
            enemies.add(new Enemy(getWidth()));
            spawnCounter = 0;
        }

        // Remove enemies that leave the screen
        enemies.removeIf(enemy -> enemy.getY() > getHeight());

        repaint();
    }
    // Handle user input like key pressesand holding keys
    private void handleInput() {

    if (upPressed) {
        player.moveUp();
    }

    if (downPressed) {
        player.moveDown();
    }

    if (leftPressed) {
        player.moveLeft();
    }

    if (rightPressed) {
        player.moveRight();
    }

    if (spacePressed) {
        System.out.println("SPACE key is being held");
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
    
}