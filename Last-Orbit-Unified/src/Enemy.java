import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.Random;

public class Enemy {
    private double x;
    private double y;
    private final int width = 36;
    private final int height = 32;
    private double speed = 3.0;

    // Movement AI
    private double horizontalSpeed = 0.0;
    private int directionTimer = 0;
    private static final Random random = new Random();

    // Shooting AI
    private int shootCooldown;

    // Color palette for Alien Spaceship (metallic armor + crimson core)
    private static final Color HULL_DARK = new Color(30, 32, 45);
    private static final Color HULL_TRIM = new Color(75, 40, 85);
    private static final Color WING_ARMOR = new Color(50, 55, 75);
    private static final Color WEAPON_ACCENT = new Color(220, 40, 60);
    private static final Color CORE_RED = new Color(255, 30, 50);
    private static final Color CORE_GLOW = new Color(255, 160, 50);
    private static final Color THRUSTER_PLASMA = new Color(160, 60, 255);

    public Enemy(int panelWidth) {
        int effectiveWidth = panelWidth > width ? panelWidth : 800;
        this.x = random.nextInt(Math.max(1, effectiveWidth - width));
        this.y = 0;
        this.shootCooldown = random.nextInt(60) + 50;
        this.horizontalSpeed = (random.nextBoolean() ? 1 : -1) * (1.5 + random.nextDouble() * 0.8);
        this.directionTimer = random.nextInt(50) + 30;
    }

    public Enemy(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.shootCooldown = random.nextInt(60) + 50;
        this.horizontalSpeed = (random.nextBoolean() ? 1 : -1) * 1.8;
        this.directionTimer = 40;
    }

    public Enemy(int startX, int startY, double speed) {
        this(startX, startY);
        this.speed = speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void move() {
        move(0, 800);
    }

    public void move(int score, int panelWidth) {
        // Downward forward thrust
        y += speed;

        // Smooth horizontal maneuver after 5000 points
        if (score >= 5000) {
            directionTimer--;
            if (directionTimer <= 0) {
                // Change horizontal drift direction smoothly
                horizontalSpeed = (random.nextBoolean() ? 1 : -1) * (1.4 + random.nextDouble() * 1.0);
                directionTimer = random.nextInt(60) + 40;
            }

            x += horizontalSpeed;

            // Strict boundary reflection without teleporting
            int minX = 10;
            int maxX = (panelWidth > 0 ? panelWidth : 800) - width - 10;
            if (x < minX) {
                x = minX;
                horizontalSpeed = Math.abs(horizontalSpeed);
            } else if (x > maxX) {
                x = maxX;
                horizontalSpeed = -Math.abs(horizontalSpeed);
            }
        }
    }

    // Handles enemy shooting at 10000+ points
    public EnemyBullet updateShooting(int score, double playerX, double playerY) {
        if (score < 10000) {
            return null;
        }

        shootCooldown--;
        if (shootCooldown <= 0) {
            shootCooldown = random.nextInt(80) + 70; // Fire every 1.4 to 3.0 seconds

            double bulletOriginX = x + width / 2.0;
            double bulletOriginY = y + height;
            double bulletSpeed = 5.0;

            return new EnemyBullet(bulletOriginX - 4, bulletOriginY, playerX, playerY, bulletSpeed);
        }

        return null;
    }

    public void draw(Graphics g) {
        int ix = (int) Math.round(x);
        int iy = (int) Math.round(y);
        int cx = ix + width / 2;

        // 1. Engine exhaust plasma flares (top rear)
        g.setColor(THRUSTER_PLASMA);
        int[] flameLX = { cx - 8, cx - 4, cx - 6 };
        int[] flameLY = { iy, iy, iy - 5 };
        g.fillPolygon(flameLX, flameLY, 3);

        int[] flameRX = { cx + 4, cx + 8, cx + 6 };
        int[] flameRY = { iy, iy, iy - 5 };
        g.fillPolygon(flameRX, flameRY, 3);

        // 2. Swept Metallic Wings
        g.setColor(WING_ARMOR);
        int[] leftWingX = { cx - 4, ix, cx - 5 };
        int[] leftWingY = { iy + 4, iy + 22, iy + 24 };
        g.fillPolygon(leftWingX, leftWingY, 3);

        int[] rightWingX = { cx + 4, ix + width, cx + 5 };
        int[] rightWingY = { iy + 4, iy + 22, iy + 24 };
        g.fillPolygon(rightWingX, rightWingY, 3);

        // 3. Wingtip Weapon Pods / Laser Cannons
        g.setColor(HULL_DARK);
        g.fillRect(ix, iy + 14, 3, 12);
        g.fillRect(ix + width - 3, iy + 14, 3, 12);

        g.setColor(WEAPON_ACCENT);
        g.fillRect(ix, iy + 24, 3, 4);
        g.fillRect(ix + width - 3, iy + 24, 3, 4);

        // 4. Main Fuselage (Central Arrowhead hull pointing down)
        g.setColor(HULL_DARK);
        int[] bodyX = { cx - 7, cx + 7, cx + 5, cx, cx - 5 };
        int[] bodyY = { iy + 2, iy + 2, iy + height - 8, iy + height, iy + height - 8 };
        g.fillPolygon(bodyX, bodyY, 5);

        // Hull armor plating accents
        g.setColor(HULL_TRIM);
        int[] trimX = { cx - 4, cx + 4, cx };
        int[] trimY = { iy + 6, iy + 6, iy + height - 4 };
        g.fillPolygon(trimX, trimY, 3);

        // 5. Glowing Red Core / Cockpit Sensor
        g.setColor(CORE_RED);
        g.fillOval(cx - 4, iy + 10, 8, 10);
        g.setColor(CORE_GLOW);
        g.fillOval(cx - 2, iy + 12, 4, 6);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 1, iy + 13, 2, 3);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public int getX() {
        return (int) Math.round(x);
    }

    public int getY() {
        return (int) Math.round(y);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public double getSpeed() {
        return speed;
    }

    public double getHorizontalSpeed() {
        return horizontalSpeed;
    }

    public void setHorizontalSpeed(double hSpeed) {
        this.horizontalSpeed = hSpeed;
    }

    public int getShootCooldown() {
        return shootCooldown;
    }

    public void setShootCooldown(int shootCooldown) {
        this.shootCooldown = shootCooldown;
    }
}
