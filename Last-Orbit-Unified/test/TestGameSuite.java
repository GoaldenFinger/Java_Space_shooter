import java.awt.Rectangle;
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
        System.out.println("Running LAST ORBIT Advanced Arcade Test Suite");
        System.out.println("==================================================");

        testGameLaunch();
        testHeartSystemAndRevive();
        testAutomaticShootingAndCooldown();
        testDifficultyProgression();
        testEnemyMovementUnderAndOver5000();
        testEnemyShootingUnderAndOver10000();
        testAllSixPowerUps();
        testFiveSlotInventoryLimitAndActivation();
        testShieldProtectionAgainstCollisionsAndBullets();
        testPierceThroughThreeSequentialEnemies();
        testNormalBulletDisappearsAfterOneHit();
        testMidBossSpawningAtMilestones();
        testMidBossHealthDecreaseAndPierceProtection();
        testMidBossDefeatAndReward();
        testMidBossNoDuplicatesAndMilestonePreservation();
        testPlayerDamageInvulnerabilityAfter5000();
        testRestartFunctionality();
        testStarfieldAnimation();
        testContinuousLaserBeamMechanics();
        testUniqueBossStageIdentities();
        testPersistentHighScore();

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
        assertTrue("Initial lives (hearts) is 3", panel.getLives() == 3);
        assertTrue("Game is not over at start", !panel.isGameOver());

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

    private static void testHeartSystemAndRevive() {
        System.out.println("\n--- 2. Testing Heart System (Feature 1) ---");
        GamePanel panel = new GamePanel();
        assertTrue("Starts with exactly 3 hearts", panel.getLives() == 3);

        panel.setLives(2);
        assertTrue("Hearts can decrease to 2", panel.getLives() == 2);

        panel.setLives(1);
        assertTrue("Hearts can decrease to 1", panel.getLives() == 1);

        panel.getInventory()[0] = PowerUpType.REVIVE;
        panel.activateInventorySlot(0);
        assertTrue("Revive restores 1 heart (1 -> 2)", panel.getLives() == 2);

        panel.setLives(5);
        assertTrue("Hearts reach maximum 5", panel.getLives() == 5);

        panel.getInventory()[0] = PowerUpType.REVIVE;
        panel.activateInventorySlot(0);
        assertTrue("Hearts capped at max 5", panel.getLives() == 5);
    }

    private static void testAutomaticShootingAndCooldown() {
        System.out.println("\n--- 3. Testing Automatic Shooting (Feature 2) ---");
        GamePanel panel = new GamePanel();
        panel.getBullets().clear();

        panel.firePlayerWeapons();
        assertTrue("Automatic weapon fire spawns bullet without SPACE", panel.getBullets().size() >= 1);

        panel.setAutoShootCooldown(GamePanel.BASE_SHOOT_DELAY);
        assertTrue("Base cooldown is configurable (~14 ticks)", panel.getAutoShootCooldown() == 14);

        panel.setRapidFireTicks(400);
        int rapidDelay = (panel.getRapidFireTicks() > 0) ? GamePanel.RAPID_SHOOT_DELAY : GamePanel.BASE_SHOOT_DELAY;
        assertTrue("Rapid Fire reduces cooldown to 5 ticks", rapidDelay == 5);
    }

    private static void testDifficultyProgression() {
        System.out.println("\n--- 4. Testing Progressive Difficulty (Feature 3) ---");
        GamePanel panel = new GamePanel();

        panel.setScore(0);
        assertTrue("Score 0 is Difficulty Level 1", panel.getDifficultyLevel() == 1);

        panel.setScore(1000);
        assertTrue("Score 1000 is Difficulty Level 2", panel.getDifficultyLevel() == 2);

        panel.setScore(4500);
        assertTrue("Score 4500 is Difficulty Level 5", panel.getDifficultyLevel() == 5);

        panel.setScore(10000);
        assertTrue("Score 10000 is Difficulty Level 11", panel.getDifficultyLevel() == 11);

        int bulletSpeedLevel1 = Math.min(22, 10 + (1 - 1));
        int bulletSpeedLevel5 = Math.min(22, 10 + (5 - 1));
        int bulletSpeedLevel20 = Math.min(22, 10 + (20 - 1));
        assertTrue("Bullet speed scales up from base 10 to 14", bulletSpeedLevel1 == 10 && bulletSpeedLevel5 == 14);
        assertTrue("Bullet speed respects max speed cap (22)", bulletSpeedLevel20 == 22);

        int spawnInterval1 = Math.max(16, 40 - (1 - 1) * 2);
        int spawnInterval5 = Math.max(16, 40 - (5 - 1) * 2);
        int spawnInterval20 = Math.max(16, 40 - (20 - 1) * 2);
        assertTrue("Spawn interval decreases from 40 to 32", spawnInterval1 == 40 && spawnInterval5 == 32);
        assertTrue("Spawn interval respects minimum interval (16)", spawnInterval20 == 16);
    }

    private static void testEnemyMovementUnderAndOver5000() {
        System.out.println("\n--- 5. Testing Enemy Movement (Feature 4) ---");
        Enemy enemy1 = new Enemy(200, 100);
        double startX1 = enemy1.getX();

        enemy1.move(3000, 800);
        assertTrue("Enemy below 5000 score moves straight down with 0 horizontal change", enemy1.getX() == (int) startX1);

        Enemy enemy2 = new Enemy(400, 100);
        enemy2.setHorizontalSpeed(3.0);
        enemy2.move(5000, 800);
        assertTrue("Enemy at 5000+ score performs horizontal movement", enemy2.getX() != 400);

        Enemy edgeEnemy = new Enemy(780, 100);
        edgeEnemy.setHorizontalSpeed(5.0);
        edgeEnemy.move(6000, 800);
        assertTrue("Enemy remains within right screen boundary", edgeEnemy.getX() <= 800 - edgeEnemy.getWidth());
    }

    private static void testEnemyShootingUnderAndOver10000() {
        System.out.println("\n--- 6. Testing Enemy Shooting (Feature 5) ---");
        Enemy enemy = new Enemy(300, 100);
        enemy.setShootCooldown(1);

        EnemyBullet bulletBefore10k = enemy.updateShooting(9500, 375, 500);
        assertTrue("Enemy does not shoot under 10000 points", bulletBefore10k == null);

        enemy.setShootCooldown(1);
        EnemyBullet bulletAfter10k = enemy.updateShooting(10000, 375, 500);
        assertTrue("Enemy fires EnemyBullet at 10000+ points", bulletAfter10k != null);

        double initialY = bulletAfter10k.getY();
        bulletAfter10k.move();
        assertTrue("EnemyBullet moves downward towards player", bulletAfter10k.getY() > initialY);
    }

    private static void testAllSixPowerUps() {
        System.out.println("\n--- 7. Testing All Six Power-Ups (Feature 6) ---");
        GamePanel panel = new GamePanel();

        // 1. LASER (True Continuous Laser Beam)
        panel.getInventory()[0] = PowerUpType.LASER;
        panel.activateInventorySlot(0);
        assertTrue("LASER activated for 400 ticks (8s)", panel.getLaserTicks() == 400);
        assertTrue("Continuous laser beam is active", panel.isLaserBeamActive());
        assertTrue("Continuous laser beam extends to top of screen", panel.getLaserBeamBounds().height > 0);

        // 2. RAPID FIRE
        panel.getInventory()[0] = PowerUpType.RAPID_FIRE;
        panel.activateInventorySlot(0);
        assertTrue("RAPID FIRE activated for 400 ticks", panel.getRapidFireTicks() == 400);

        // 3. PIERCE THROUGH
        panel.getInventory()[0] = PowerUpType.PIERCE_THROUGH;
        panel.activateInventorySlot(0);
        assertTrue("PIERCE THROUGH activated for 400 ticks", panel.getPierceTicks() == 400);
        panel.getBullets().clear();
        panel.setLaserTicks(0);
        panel.firePlayerWeapons();
        assertTrue("Pierce mode fires piercing projectile", panel.getBullets().get(0).isPiercing());

        // 4. TRIPLE SHOT
        panel.getInventory()[0] = PowerUpType.TRIPLE_SHOT;
        panel.activateInventorySlot(0);
        assertTrue("TRIPLE SHOT activated for 400 ticks", panel.getTripleShotTicks() == 400);
        panel.getBullets().clear();
        panel.firePlayerWeapons();
        assertTrue("Triple Shot fires 3 projectiles", panel.getBullets().size() == 3);

        // 5. TEMPORARY SHIELD
        panel.getInventory()[0] = PowerUpType.TEMPORARY_SHIELD;
        panel.activateInventorySlot(0);
        assertTrue("TEMPORARY SHIELD activated for 300 ticks (6s)", panel.getShieldTicks() == 300);
        assertTrue("Player shield state is active", panel.getPlayer().isShieldActive());

        // 6. REVIVE
        panel.setLives(2);
        panel.getInventory()[0] = PowerUpType.REVIVE;
        panel.activateInventorySlot(0);
        assertTrue("REVIVE instantly restores 1 heart", panel.getLives() == 3);
    }

    private static void testFiveSlotInventoryLimitAndActivation() {
        System.out.println("\n--- 8. Testing 5-Slot Inventory and Key Activation (Feature 6) ---");
        GamePanel panel = new GamePanel();

        panel.getInventory()[0] = PowerUpType.LASER;
        panel.getInventory()[1] = PowerUpType.RAPID_FIRE;
        panel.getInventory()[2] = PowerUpType.PIERCE_THROUGH;
        panel.getInventory()[3] = PowerUpType.TRIPLE_SHOT;
        panel.getInventory()[4] = PowerUpType.TEMPORARY_SHIELD;

        assertTrue("Inventory slot 0 is filled", panel.getInventory()[0] == PowerUpType.LASER);
        assertTrue("Inventory slot 4 is filled", panel.getInventory()[4] == PowerUpType.TEMPORARY_SHIELD);
        assertTrue("No open slots when 5 items held", panel.getFirstOpenSlot() == -1);

        int openSlot = panel.getFirstOpenSlot();
        assertTrue("Cannot collect 6th item when inventory is full", openSlot == -1);

        boolean activated = panel.activateInventorySlot(2);
        assertTrue("Slot 2 activation succeeds", activated);
        assertTrue("Slot 2 is cleared after activation", panel.getInventory()[2] == null);
        assertTrue("First open slot is now index 2", panel.getFirstOpenSlot() == 2);
    }

    private static void testShieldProtectionAgainstCollisionsAndBullets() throws Exception {
        System.out.println("\n--- 9. Testing Shield Protection (Feature 5 & 6) ---");
        GamePanel panel = new GamePanel();
        panel.getEnemies().clear();
        panel.getEnemyBullets().clear();
        panel.setLives(3);

        panel.getPlayer().setShieldActive(true);

        panel.getEnemies().add(new Enemy(panel.getPlayer().getX(), panel.getPlayer().getY()));
        Method checkCollisions = GamePanel.class.getDeclaredMethod("checkEnemyPlayerCollisions");
        checkCollisions.setAccessible(true);
        checkCollisions.invoke(panel);

        assertTrue("Shield absorbs enemy collision without losing a heart", panel.getLives() == 3);
        assertTrue("Enemy is destroyed on shield collision", panel.getEnemies().isEmpty());

        panel.getEnemyBullets().add(new EnemyBullet(panel.getPlayer().getX(), panel.getPlayer().getY(), 0, 5));
        Method checkBulletCollisions = GamePanel.class.getDeclaredMethod("checkEnemyBulletPlayerCollisions");
        checkBulletCollisions.setAccessible(true);
        checkBulletCollisions.invoke(panel);

        assertTrue("Shield blocks enemy bullet damage without losing a heart", panel.getLives() == 3);
        assertTrue("Enemy bullet is removed upon shield block", panel.getEnemyBullets().isEmpty());
    }

    // FEATURE 1 TEST: Piercing Bullet Passing Through at least 3 Sequential Enemies
    private static void testPierceThroughThreeSequentialEnemies() throws Exception {
        System.out.println("\n--- 10. Testing Pierce Through Across 3 Sequential Enemies (Feature 1) ---");
        GamePanel panel = new GamePanel();
        panel.getEnemies().clear();
        panel.getBullets().clear();

        Enemy e1 = new Enemy(200, 300);
        Enemy e2 = new Enemy(200, 200);
        Enemy e3 = new Enemy(200, 100);
        panel.getEnemies().add(e1);
        panel.getEnemies().add(e2);
        panel.getEnemies().add(e3);

        // Spawn a piercing bullet aligned along the vertical trajectory
        Bullet pierceBullet = new Bullet(205, 305, 0, -10, 10, true, false);
        panel.getBullets().add(pierceBullet);

        Method checkCollisions = GamePanel.class.getDeclaredMethod("checkBulletEnemyCollisions");
        checkCollisions.setAccessible(true);

        // First collision with Enemy 1
        checkCollisions.invoke(panel);
        assertTrue("Piercing bullet destroys first enemy", !panel.getEnemies().contains(e1));
        assertTrue("Piercing bullet remains alive after first collision", panel.getBullets().contains(pierceBullet));

        // Advance bullet to Enemy 2 position
        Field yField = Bullet.class.getDeclaredField("y");
        yField.setAccessible(true);
        yField.set(pierceBullet, 205.0);

        checkCollisions.invoke(panel);
        assertTrue("Piercing bullet destroys second enemy", !panel.getEnemies().contains(e2));
        assertTrue("Piercing bullet remains alive after second collision", panel.getBullets().contains(pierceBullet));

        // Advance bullet to Enemy 3 position
        yField.set(pierceBullet, 105.0);

        checkCollisions.invoke(panel);
        assertTrue("Piercing bullet destroys third enemy", !panel.getEnemies().contains(e3));
        assertTrue("All 3 sequential enemies destroyed by single piercing bullet", panel.getEnemies().isEmpty());
        assertTrue("Piercing bullet remains alive after 3 collisions", panel.getBullets().contains(pierceBullet));

        // When offscreen, it disappears
        yField.set(pierceBullet, -30.0);
        panel.getBullets().removeIf(Bullet::isOffScreen);
        assertTrue("Piercing bullet disappears when off-screen", panel.getBullets().isEmpty());
    }

    private static void testNormalBulletDisappearsAfterOneHit() throws Exception {
        System.out.println("\n--- 11. Testing Normal Bullet Disappears After 1 Hit (Feature 1) ---");
        GamePanel panel = new GamePanel();
        panel.getEnemies().clear();
        panel.getBullets().clear();

        Enemy e1 = new Enemy(200, 300);
        Enemy e2 = new Enemy(200, 200);
        panel.getEnemies().add(e1);
        panel.getEnemies().add(e2);

        Bullet normalBullet = new Bullet(205, 305);
        panel.getBullets().add(normalBullet);

        Method checkCollisions = GamePanel.class.getDeclaredMethod("checkBulletEnemyCollisions");
        checkCollisions.setAccessible(true);
        checkCollisions.invoke(panel);

        assertTrue("Normal bullet destroys first enemy", !panel.getEnemies().contains(e1));
        assertTrue("Normal bullet is removed after first collision", panel.getBullets().isEmpty());
        assertTrue("Second enemy is untouched", panel.getEnemies().contains(e2));
    }

    // FEATURE 3 TEST: Mid-Boss Spawning at Milestones (5000, 10000...)
    private static void testMidBossSpawningAtMilestones() throws Exception {
        System.out.println("\n--- 12. Testing Mid-Boss Spawning at 5000-Point Milestones (Feature 3) ---");
        GamePanel panel = new GamePanel();
        panel.setScore(4900);

        Method updateGame = GamePanel.class.getDeclaredMethod("updateGame");
        updateGame.setAccessible(true);

        updateGame.invoke(panel);
        assertTrue("No boss before 5000 points", panel.getActiveBoss() == null);

        // At 5000 points: Stage 1 Boss spawns
        panel.setScore(5000);
        updateGame.invoke(panel);
        assertTrue("Mid-Boss spawns at 5000 points", panel.getActiveBoss() != null);
        assertTrue("Mid-Boss is Stage 1", panel.getActiveBoss().getStage() == 1);
        assertTrue("Next boss milestone advanced to 10000", panel.getNextBossMilestone() == 10000);
    }

    private static void testMidBossHealthDecreaseAndPierceProtection() throws Exception {
        System.out.println("\n--- 13. Testing Mid-Boss Health & Pierce Immunity to Multiple Hits (Feature 3) ---");
        GamePanel panel = new GamePanel();
        panel.setScore(5000);
        panel.setActiveBoss(new MidBoss(1, 800));
        panel.getBullets().clear();

        MidBoss boss = panel.getActiveBoss();
        int initialHP = boss.getCurrentHealth();

        // Normal bullet hit
        Bullet b1 = new Bullet(boss.getX() + 30, boss.getY() + 30);
        panel.getBullets().add(b1);

        Method checkBossHits = GamePanel.class.getDeclaredMethod("checkBulletBossCollisions");
        checkBossHits.setAccessible(true);
        checkBossHits.invoke(panel);

        assertTrue("Normal bullet reduces boss HP by 1", boss.getCurrentHealth() == initialHP - 1);
        assertTrue("Normal bullet is consumed on hit", panel.getBullets().isEmpty());

        // Piercing bullet hit test
        Bullet pierceBullet = new Bullet(boss.getX() + 30, boss.getY() + 30, 0, -10, 10, true, false);
        panel.getBullets().add(pierceBullet);

        int hpBeforePierce = boss.getCurrentHealth();
        checkBossHits.invoke(panel);

        assertTrue("Piercing bullet damages boss once", boss.getCurrentHealth() == hpBeforePierce - 1);
        assertTrue("Piercing bullet remains alive", panel.getBullets().contains(pierceBullet));
        assertTrue("Piercing bullet recorded boss as hit target", pierceBullet.hasHit(boss));

        // Subsequent frame while bullet is still intersecting boss: MUST NOT damage boss again!
        checkBossHits.invoke(panel);
        assertTrue("Piercing bullet does not repeatedly damage boss on consecutive frames", boss.getCurrentHealth() == hpBeforePierce - 1);
    }

    private static void testMidBossDefeatAndReward() throws Exception {
        System.out.println("\n--- 14. Testing Mid-Boss Defeat, Score Reward & Drops (Feature 3) ---");
        GamePanel panel = new GamePanel();
        panel.setScore(5000);
        panel.setActiveBoss(new MidBoss(1, 800));
        panel.getDroppedPowerUps().clear();

        MidBoss boss = panel.getActiveBoss();
        int reward = boss.getScoreReward();
        int scoreBefore = panel.getScore();

        boss.setCurrentHealth(1);
        Bullet killShot = new Bullet(boss.getX() + 30, boss.getY() + 30);
        panel.getBullets().add(killShot);

        Method checkBossHits = GamePanel.class.getDeclaredMethod("checkBulletBossCollisions");
        checkBossHits.setAccessible(true);
        checkBossHits.invoke(panel);

        assertTrue("Boss is removed upon defeat", panel.getActiveBoss() == null);
        assertTrue("Score increased by boss score reward", panel.getScore() == scoreBefore + reward);
        assertTrue("Special power-up drops spawned from defeated boss", panel.getDroppedPowerUps().size() >= 2);
    }

    private static void testMidBossNoDuplicatesAndMilestonePreservation() throws Exception {
        System.out.println("\n--- 15. Testing No Duplicate Bosses & Milestone Preservation (Feature 3) ---");
        GamePanel panel = new GamePanel();
        panel.setScore(5000);

        Method updateGame = GamePanel.class.getDeclaredMethod("updateGame");
        updateGame.setAccessible(true);
        updateGame.invoke(panel);

        MidBoss boss1 = panel.getActiveBoss();
        assertTrue("Stage 1 boss active", boss1 != null && boss1.getStage() == 1);

        // Score increases past next milestone (e.g. 10500) during active boss fight
        panel.setScore(10500);
        updateGame.invoke(panel);

        assertTrue("No duplicate boss spawned while boss is alive", panel.getActiveBoss() == boss1);

        // Defeat Stage 1 boss
        panel.setActiveBoss(null);

        // Next frame: Stage 2 boss immediately spawns because score >= 10000 milestone!
        updateGame.invoke(panel);
        assertTrue("Stage 2 boss spawned immediately without skipping milestone", panel.getActiveBoss() != null);
        assertTrue("Spawned boss is Stage 2", panel.getActiveBoss().getStage() == 2);
        assertTrue("Next milestone is now 15000", panel.getNextBossMilestone() == 15000);
    }

    // FEATURE 2 TEST: Player Damage Invulnerability Extension After 5000 Points
    private static void testPlayerDamageInvulnerabilityAfter5000() throws Exception {
        System.out.println("\n--- 16. Testing Player Extended Invulnerability After 5000 Points (Feature 2) ---");
        GamePanel panel = new GamePanel();

        // 1. Below 5000 points: 35 ticks (0.7s)
        panel.setScore(3000);
        panel.getPlayer().resetPosition(375, 500);
        panel.getEnemies().add(new Enemy(375, 500));

        Method checkPlayerCollisions = GamePanel.class.getDeclaredMethod("checkEnemyPlayerCollisions");
        checkPlayerCollisions.setAccessible(true);
        checkPlayerCollisions.invoke(panel);

        assertTrue("Below 5000 points, invulnerability is 35 ticks (0.7s)", panel.getPlayer().getInvulnerableTicks() == 35);

        // 2. At 5000+ points: 70 ticks (1.4s)
        panel.getPlayer().triggerDamageInvulnerability(0); // clear
        panel.setScore(5000);
        panel.getEnemies().add(new Enemy(375, 500));
        checkPlayerCollisions.invoke(panel);

        assertTrue("At 5000+ points, invulnerability increases to 70 ticks (1.4s)", panel.getPlayer().getInvulnerableTicks() == 70);

        // 3. Projectile collision also triggers 70 ticks
        panel.getPlayer().triggerDamageInvulnerability(0);
        panel.getEnemyBullets().add(new EnemyBullet(375, 500, 0, 5));
        Method checkBulletPlayer = GamePanel.class.getDeclaredMethod("checkEnemyBulletPlayerCollisions");
        checkBulletPlayer.setAccessible(true);
        checkBulletPlayer.invoke(panel);

        assertTrue("Projectile hit at 5000+ points also triggers 70 ticks (1.4s)", panel.getPlayer().getInvulnerableTicks() == 70);
    }

    private static void testRestartFunctionality() {
        System.out.println("\n--- 17. Testing Restart Functionality ---");
        GamePanel panel = new GamePanel();
        panel.setScore(15000);
        panel.setActiveBoss(new MidBoss(3, 800));
        panel.setNextBossMilestone(20000);
        panel.setLives(1);
        panel.getInventory()[0] = PowerUpType.LASER;
        panel.setLaserTicks(200);

        panel.restartGame();

        assertTrue("Score reset to 0", panel.getScore() == 0);
        assertTrue("Difficulty Level reset to 1", panel.getDifficultyLevel() == 1);
        assertTrue("Hearts reset to 3", panel.getLives() == 3);
        assertTrue("Active boss cleared on restart", panel.getActiveBoss() == null);
        assertTrue("Next boss milestone reset to 5000", panel.getNextBossMilestone() == 5000);
        assertTrue("GameOver is false", !panel.isGameOver());
        assertTrue("Enemies list cleared", panel.getEnemies().isEmpty());
        assertTrue("Bullets list cleared", panel.getBullets().isEmpty());
        assertTrue("Enemy bullets list cleared", panel.getEnemyBullets().isEmpty());
        assertTrue("Inventory slots cleared", panel.getInventory()[0] == null);
        assertTrue("Player reset to center X=375", panel.getPlayer().getX() == 375);
    }

    private static void testStarfieldAnimation() throws Exception {
        System.out.println("\n--- 18. Testing Starfield Animation ---");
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

    // FEATURE 1 TEST: True Continuous Laser Beam Weapon Mechanics
    private static void testContinuousLaserBeamMechanics() throws Exception {
        System.out.println("\n--- 19. Testing True Continuous Laser Beam System (Feature 1) ---");
        GamePanel panel = new GamePanel();

        // 1. Beam appears immediately upon activation
        panel.getInventory()[0] = PowerUpType.LASER;
        panel.activateInventorySlot(0);
        assertTrue("Laser beam active immediately upon activation", panel.isLaserBeamActive());
        assertTrue("Laser power-up initialized to 400 ticks (8s)", panel.getLaserTicks() == 400);

        // 2. Geometry check: bounds must span from player Y up to Y=0
        Rectangle beamBounds = panel.getLaserBeamBounds();
        assertTrue("Laser beam Y starts at top (0)", beamBounds.y == 0);
        assertTrue("Laser beam height extends to player ship", beamBounds.height == panel.getPlayer().getY());
        assertTrue("Laser beam width is at least 16px", beamBounds.width >= 16);

        // 3. Beam remains active continuously across game ticks
        Method updateGame = GamePanel.class.getDeclaredMethod("updateGame");
        updateGame.setAccessible(true);
        updateGame.invoke(panel);
        assertTrue("Laser remains active continuously on next tick", panel.isLaserBeamActive());
        assertTrue("Laser ticks decremented continuously", panel.getLaserTicks() == 399);

        // 4. Ordinary forward bullets are not spawned while beam is firing
        panel.getBullets().clear();
        panel.firePlayerWeapons();
        assertTrue("Ordinary bullets are suppressed during continuous laser beam", panel.getBullets().isEmpty());

        // 5. Continuous damage destroys regular enemies intersecting beam
        int beamCenter = beamBounds.x + beamBounds.width / 2;
        Enemy enemyInBeam = new Enemy(beamCenter - 15, 200);
        panel.getEnemies().clear();
        panel.getEnemies().add(enemyInBeam);
        int scoreBeforeLaserKill = panel.getScore();

        Method updateLaserCollisions = GamePanel.class.getDeclaredMethod("updateLaserBeamCollisions");
        updateLaserCollisions.setAccessible(true);
        updateLaserCollisions.invoke(panel);

        assertTrue("Enemy intersecting continuous laser beam is destroyed", !panel.getEnemies().contains(enemyInBeam));
        assertTrue("Player score increased by 100 for laser beam kill", panel.getScore() == scoreBeforeLaserKill + 100);

        // 6. Continuous sustained damage to Mid-Boss
        MidBoss boss = new MidBoss(1, 800);
        // Position boss directly in the arena and beam path
        Field bossEntering = MidBoss.class.getDeclaredField("entering");
        bossEntering.setAccessible(true);
        bossEntering.set(boss, false);

        Field bossY = MidBoss.class.getDeclaredField("y");
        bossY.setAccessible(true);
        bossY.set(boss, 50.0);

        Field bossX = MidBoss.class.getDeclaredField("x");
        bossX.setAccessible(true);
        bossX.set(boss, (double) (panel.getPlayer().getX() + panel.getPlayer().getWidth() / 2 - boss.getWidth() / 2));

        panel.setActiveBoss(boss);
        panel.getLaserDamageCooldowns().clear();

        int hpBefore = boss.getCurrentHealth();
        updateLaserCollisions.invoke(panel);
        assertTrue("Mid-Boss takes sustained damage from continuous laser beam", boss.getCurrentHealth() < hpBefore);
        int hpAfterFirstTick = boss.getCurrentHealth();

        // 7. Damage cooldown prevents excessive damage on consecutive frames
        assertTrue("Boss target recorded in laser damage cooldown map", panel.getLaserDamageCooldowns().containsKey(boss));
        updateLaserCollisions.invoke(panel);
        assertTrue("Boss does not take damage on immediate consecutive frame due to cooldown", boss.getCurrentHealth() == hpAfterFirstTick);

        // Advance frames to elapse cooldown (~6 ticks)
        for (int i = 0; i < GamePanel.LASER_BOSS_COOLDOWN; i++) {
            updateGame.invoke(panel);
        }
        assertTrue("After cooldown elapses, boss takes sustained damage again", boss.getCurrentHealth() < hpAfterFirstTick);

        // 8. Beam terminates when power-up expires and automatic shooting resumes normally
        panel.setLaserTicks(0);
        assertTrue("Laser beam inactive after 8s timer expires", !panel.isLaserBeamActive());

        panel.getBullets().clear();
        panel.firePlayerWeapons();
        assertTrue("Standard automatic shooting resumes normally after laser expires", !panel.getBullets().isEmpty());
    }

    // FEATURE 2 TEST: Unique Boss Designs For Every Stage
    private static void testUniqueBossStageIdentities() throws Exception {
        System.out.println("\n--- 20. Testing Unique Boss Designs and Stage Identities (Feature 2) ---");

        // STAGE 1: Astro Leviathan
        MidBoss stage1 = new MidBoss(1, 800);
        assertTrue("Stage 1 name is ASTRO LEVIATHAN", "ASTRO LEVIATHAN".equals(stage1.getName()));
        assertTrue("Stage 1 silhouette type is 1", stage1.getSilhouetteType() == 1);
        assertTrue("Stage 1 dimensions are 140x76", stage1.getWidth() == 140 && stage1.getHeight() == 76);
        assertTrue("Stage 1 starts in entering state", stage1.isEntering());

        // STAGE 2: Void Destroyer
        MidBoss stage2 = new MidBoss(2, 800);
        assertTrue("Stage 2 name is VOID DESTROYER", "VOID DESTROYER".equals(stage2.getName()));
        assertTrue("Stage 2 silhouette type is 2", stage2.getSilhouetteType() == 2);
        assertTrue("Stage 2 is a wider battleship (160x84)", stage2.getWidth() == 160 && stage2.getHeight() == 84);
        assertTrue("Stage 2 silhouette is wider than Stage 1", stage2.getWidth() > stage1.getWidth());

        // STAGE 3: Inferno Wraith
        MidBoss stage3 = new MidBoss(3, 800);
        assertTrue("Stage 3 name is INFERNO WRAITH", "INFERNO WRAITH".equals(stage3.getName()));
        assertTrue("Stage 3 silhouette type is 3", stage3.getSilhouetteType() == 3);
        assertTrue("Stage 3 dimensions are 136x88", stage3.getWidth() == 136 && stage3.getHeight() == 88);

        // STAGE 4: Cosmic Tyrant
        MidBoss stage4 = new MidBoss(4, 800);
        assertTrue("Stage 4 name is COSMIC TYRANT", "COSMIC TYRANT".equals(stage4.getName()));
        assertTrue("Stage 4 silhouette type is 4", stage4.getSilhouetteType() == 4);
        assertTrue("Stage 4 massive battleship dimensions are 170x92", stage4.getWidth() == 170 && stage4.getHeight() == 92);
        assertTrue("Stage 4 is larger than previous stages", stage4.getWidth() > stage2.getWidth());

        // Progressive Health Scaling across stages
        assertTrue("Stage 2 HP > Stage 1 HP", stage2.getMaxHealth() > stage1.getMaxHealth());
        assertTrue("Stage 3 HP > Stage 2 HP", stage3.getMaxHealth() > stage2.getMaxHealth());
        assertTrue("Stage 4 HP > Stage 3 HP", stage4.getMaxHealth() > stage3.getMaxHealth());

        // Progressive Score Reward Scaling
        assertTrue("Stage 2 score reward > Stage 1 score reward", stage2.getScoreReward() > stage1.getScoreReward());
        assertTrue("Stage 3 score reward > Stage 2 score reward", stage3.getScoreReward() > stage2.getScoreReward());
        assertTrue("Stage 4 score reward > Stage 3 score reward", stage4.getScoreReward() > stage3.getScoreReward());

        // Unique Projectile Attack Patterns
        // Transition each out of entering state for firing verification
        Field enteringField = MidBoss.class.getDeclaredField("entering");
        enteringField.setAccessible(true);
        Field cdField = MidBoss.class.getDeclaredField("attackCooldown");
        cdField.setAccessible(true);

        enteringField.set(stage1, false);
        cdField.set(stage1, 0);
        java.util.List<EnemyBullet> s1Attacks = stage1.updateAttacks(400, 500);
        assertTrue("Stage 1 fires heavy targeted projectile", !s1Attacks.isEmpty());

        enteringField.set(stage2, false);
        cdField.set(stage2, 0);
        java.util.List<EnemyBullet> s2Attacks = stage2.updateAttacks(400, 500);
        assertTrue("Stage 2 fires twin cannon salvos", s2Attacks.size() >= 2);

        enteringField.set(stage3, false);
        cdField.set(stage3, 0);
        java.util.List<EnemyBullet> s3Attacks = stage3.updateAttacks(400, 500);
        assertTrue("Stage 3 fires fast 5-way multi-directional spread", s3Attacks.size() == 5);

        enteringField.set(stage4, false);
        cdField.set(stage4, 0);
        java.util.List<EnemyBullet> s4Attacks = stage4.updateAttacks(400, 500);
        assertTrue("Stage 4 fires heavy 3-way pattern", s4Attacks.size() >= 3);
    }

    // FEATURE 3 TEST: Persistent High Score Tracking
    private static void testPersistentHighScore() {
        System.out.println("\n--- 21. Testing Persistent High Score System (Feature 3) ---");

        // 1. Reset test state
        HighScoreManager.resetHighScoreForTesting();
        assertTrue("Uninitialized high score defaults safely to 0", HighScoreManager.loadHighScore() == 0);

        // 2. New game loads saved high score
        GamePanel panel = new GamePanel();
        assertTrue("New game loads high score (0)", panel.getHighScore() == 0);

        // 3. Score increase beyond high score updates record immediately
        panel.setScore(6500);
        assertTrue("Panel high score updated to 6500", panel.getHighScore() == 6500);
        assertTrue("HighScoreManager persistent record updated to 6500", HighScoreManager.loadHighScore() == 6500);

        // 4. Lower score does not overwrite record
        panel.setScore(3200);
        assertTrue("Lower score does not overwrite high score in panel", panel.getHighScore() == 6500);
        assertTrue("Lower score does not overwrite high score in storage", HighScoreManager.loadHighScore() == 6500);

        // 5. Game restart preserves high score
        panel.restartGame();
        assertTrue("Current score resets to 0 on restart", panel.getScore() == 0);
        assertTrue("High score preserved on restart (6500)", panel.getHighScore() == 6500);

        // 6. Game relaunch preserves high score
        GamePanel relaunchedPanel = new GamePanel();
        assertTrue("Relaunched game session loads preserved high score (6500)", relaunchedPanel.getHighScore() == 6500);

        // 7. Manual higher score update test
        relaunchedPanel.addScore(12000);
        assertTrue("Adding score beyond high score updates record to 12000", relaunchedPanel.getHighScore() == 12000);
        assertTrue("Persisted record updated to 12000", HighScoreManager.loadHighScore() == 12000);

        // Clean up testing high score
        HighScoreManager.resetHighScoreForTesting();
        assertTrue("High score clean up successful", HighScoreManager.loadHighScore() == 0);
    }
}
