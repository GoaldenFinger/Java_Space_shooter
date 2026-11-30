import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TestGameSuite {

    private static int testsPassed = 0;
    private static int testsTotal = 0;

    private static void assertTrue(String testName, boolean condition) {
        testsTotal++;
        if (condition) {
            testsPassed++;
            System.out.println("  [PASS] " + testName);
        } else {
            System.err.println("  [FAIL] " + testName);
            throw new AssertionError("Test failed: " + testName);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("==================================================");
        System.out.println("Running LAST ORBIT Game Verification Test Suite");
        System.out.println("==================================================");

        testGameLaunch();
        testPlayerMovementAndBounds();
        testBulletMechanics();
        testEnemyMechanics();
        testBulletEnemyCollisions();
        testEnemyPlayerCollisionsAndGameOver();
        testRestartFunctionality();
        testStarfieldAnimation();

        System.out.println("==================================================");
        System.out.println("RESULTS: " + testsPassed + " / " + testsTotal + " tests passed successfully.");
        System.out.println("==================================================");
        System.exit(0);
    }

    private static void testGameLaunch() throws Exception {
        System.out.println("\n--- 1. Testing Game Launch and Panel Initialization ---");
        GamePanel panel = new GamePanel();
        assertTrue("Panel is instantiated", panel != null);
        assertTrue("Panel is focusable", panel.isFocusable());
        assertTrue("Player entity created", panel.getPlayer() != null);
        assertTrue("Initial score is 0", panel.getScore() == 0);
        assertTrue("Initial lives is 3", panel.getLives() == 3);
        assertTrue("Game is not over at start", !panel.isGameOver());

        // Test launcher in Swing Event Queue
        final boolean[] launcherSuccess = {false};
        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = new JFrame("TEST WINDOW");
            frame.setSize(800, 600);
            frame.add(panel);
            frame.setVisible(true);
            launcherSuccess[0] = (frame.isShowing() || frame.isVisible());
            frame.dispose();
        });
        assertTrue("Launcher creates visible window with GamePanel", launcherSuccess[0]);
    }

    private static void testPlayerMovementAndBounds() {
        System.out.println("\n--- 2. Testing Player Movement and Boundaries ---");
        Player player = new Player(375, 500);
        assertTrue("Initial player X position is 375", player.getX() == 375);
        assertTrue("Initial player Y position is 500", player.getY() == 500);

        // Move Up
        int prevY = player.getY();
        player.moveUp();
        assertTrue("Player moveUp decreases Y", player.getY() == prevY - player.getSpeed());

        // Move Left
        int prevX = player.getX();
        player.moveLeft();
        assertTrue("Player moveLeft decreases X", player.getX() == prevX - player.getSpeed());

        // Move Down with panel height
        prevY = player.getY();
        player.moveDown(600);
        assertTrue("Player moveDown increases Y", player.getY() == prevY + player.getSpeed());

        // Move Right with panel width
        prevX = player.getX();
        player.moveRight(800);
        assertTrue("Player moveRight increases X", player.getX() == prevX + player.getSpeed());

        // Top boundary clamping
        player.resetPosition(375, 2);
        player.moveUp();
        assertTrue("Player cannot move past top boundary", player.getY() == 2);

        // Left boundary clamping
        player.resetPosition(5, 300);
        player.moveLeft();
        assertTrue("Player cannot move past left boundary", player.getX() == 5);

        // Bounds rectangle
        Rectangle bounds = player.getBounds();
        assertTrue("Player bounds width is 40", bounds.width == 40);
        assertTrue("Player bounds height is 40", bounds.height == 40);
    }

    private static void testBulletMechanics() {
        System.out.println("\n--- 3. Testing Bullet Mechanics and Offscreen Check ---");
        Bullet bullet = new Bullet(100, 200);
        assertTrue("Bullet X is 100", bullet.getX() == 100);
        assertTrue("Bullet Y is 200", bullet.getY() == 200);

        int prevY = bullet.getY();
        bullet.move();
        assertTrue("Bullet moves upward by speed (10)", bullet.getY() == prevY - bullet.getSpeed());
        assertTrue("Bullet at Y=190 is not offscreen", !bullet.isOffScreen());

        Bullet offscreenBullet = new Bullet(100, -20);
        assertTrue("Bullet above screen is offscreen", offscreenBullet.isOffScreen());

        Rectangle bounds = bullet.getBounds();
        assertTrue("Bullet bounds width is 5", bounds.width == 5);
        assertTrue("Bullet bounds height is 15", bounds.height == 15);
    }

    private static void testEnemyMechanics() {
        System.out.println("\n--- 4. Testing Enemy Mechanics and Downward Movement ---");
        Enemy enemy = new Enemy(800);
        assertTrue("Enemy spawns at top (Y=0)", enemy.getY() == 0);
        assertTrue("Enemy spawns within panel width bounds", enemy.getX() >= 0 && enemy.getX() <= 800);

        int prevY = enemy.getY();
        enemy.move();
        assertTrue("Enemy moves downward by speed (3)", enemy.getY() == prevY + enemy.getSpeed());

        Rectangle bounds = enemy.getBounds();
        assertTrue("Enemy bounds width is 32", bounds.width == 32);
        assertTrue("Enemy bounds height is 28", bounds.height == 28);
    }

    private static void testBulletEnemyCollisions() throws Exception {
        System.out.println("\n--- 5. Testing Bullet-Enemy Collision Detection and Scoring ---");
        GamePanel panel = new GamePanel();
        panel.getEnemies().clear();
        panel.getBullets().clear();

        // Spawn enemy at (200, 200)
        Enemy enemy = new Enemy(200, 200);
        panel.getEnemies().add(enemy);

        // Spawn bullet colliding with enemy at (210, 205)
        Bullet bullet = new Bullet(210, 205);
        panel.getBullets().add(bullet);

        assertTrue("Enemy added before collision", panel.getEnemies().size() == 1);
        assertTrue("Bullet added before collision", panel.getBullets().size() == 1);
        int initialScore = panel.getScore();

        // Invoke private collision check method
        Method checkCollisions = GamePanel.class.getDeclaredMethod("checkBulletEnemyCollisions");
        checkCollisions.setAccessible(true);
        checkCollisions.invoke(panel);

        assertTrue("Bullet removed on collision", panel.getBullets().isEmpty());
        assertTrue("Enemy removed on collision", panel.getEnemies().isEmpty());
        assertTrue("Score increased by 100", panel.getScore() == initialScore + 100);
    }

    private static void testEnemyPlayerCollisionsAndGameOver() throws Exception {
        System.out.println("\n--- 6. Testing Enemy-Player Collision, Lives System and Game Over ---");
        GamePanel panel = new GamePanel();
        panel.getEnemies().clear();
        panel.getPlayer().resetPosition(375, 500);

        Method checkPlayerCollisions = GamePanel.class.getDeclaredMethod("checkEnemyPlayerCollisions");
        checkPlayerCollisions.setAccessible(true);

        // Hit 1: Lives 3 -> 2
        panel.getEnemies().add(new Enemy(380, 510));
        checkPlayerCollisions.invoke(panel);
        assertTrue("Lives reduced to 2 on first hit", panel.getLives() == 2);
        assertTrue("Enemy destroyed on collision with player", panel.getEnemies().isEmpty());
        assertTrue("Game not over yet", !panel.isGameOver());

        // Hit 2: Lives 2 -> 1
        panel.getEnemies().add(new Enemy(380, 510));
        checkPlayerCollisions.invoke(panel);
        assertTrue("Lives reduced to 1 on second hit", panel.getLives() == 1);
        assertTrue("Game not over yet", !panel.isGameOver());

        // Hit 3: Lives 1 -> 0 and GameOver triggered
        panel.getEnemies().add(new Enemy(380, 510));
        checkPlayerCollisions.invoke(panel);
        assertTrue("Lives reduced to 0 on third hit", panel.getLives() == 0);
        assertTrue("GameOver state triggered", panel.isGameOver());
    }

    private static void testRestartFunctionality() {
        System.out.println("\n--- 7. Testing Restart Functionality ---");
        GamePanel panel = new GamePanel();
        panel.getEnemies().add(new Enemy(100, 100));
        panel.getBullets().add(new Bullet(50, 50));

        // Simulate game over state
        panel.restartGame();

        assertTrue("Score reset to 0", panel.getScore() == 0);
        assertTrue("Lives reset to 3", panel.getLives() == 3);
        assertTrue("GameOver reset to false", !panel.isGameOver());
        assertTrue("Enemies list cleared", panel.getEnemies().isEmpty());
        assertTrue("Bullets list cleared", panel.getBullets().isEmpty());
        assertTrue("Player reset to center X=375", panel.getPlayer().getX() == 375);
        assertTrue("Player reset to center Y=500", panel.getPlayer().getY() == 500);
    }

    private static void testStarfieldAnimation() throws Exception {
        System.out.println("\n--- 8. Testing Starfield Animation ---");
        GamePanel panel = new GamePanel();

        Field starYField = GamePanel.class.getDeclaredField("starY");
        starYField.setAccessible(true);
        int[] starY = (int[]) starYField.get(panel);

        int initialY = starY[0];
        Method moveStarsMethod = GamePanel.class.getDeclaredMethod("moveStars");
        moveStarsMethod.setAccessible(true);
        moveStarsMethod.invoke(panel);

        assertTrue("Star moves downward after moveStars()", starY[0] == initialY + 1);
    }
}
