import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.HashSet;
import java.util.Set;

public class Bullet {
    private double x;
    private double y;
    private double dx;
    private double dy;
    private int width = 5;
    private int height = 15;
    private double speed;
    private boolean piercing = false;
    private boolean laser = false;
    private final Set<Object> hitTargets = new HashSet<>();

    public Bullet(int x, int y) {
        this(x, y, 0, -10.0, 10.0, false, false);
    }

    public Bullet(double x, double y, double dx, double dy, double speed, boolean piercing, boolean laser) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.speed = speed;
        this.piercing = piercing || laser;
        this.laser = laser;

        if (laser) {
            this.width = 10;
            this.height = 30;
        } else {
            this.width = 5;
            this.height = 15;
        }
    }

    public void move() {
        x += dx;
        y += dy;
    }

    public void draw(Graphics g) {
        int ix = (int) Math.round(x);
        int iy = (int) Math.round(y);

        if (laser) {
            // Intense energy beam with white core
            g.setColor(new Color(0, 255, 210));
            g.fillRoundRect(ix - 1, iy, width + 2, height, 4, 4);
            g.setColor(Color.WHITE);
            g.fillRoundRect(ix + 2, iy + 2, Math.max(1, width - 4), Math.max(1, height - 4), 2, 2);
        } else if (piercing) {
            // High-energy purple plasma
            g.setColor(new Color(180, 80, 255));
            g.fillOval(ix, iy, width, height);
            g.setColor(Color.WHITE);
            g.fillOval(ix + 1, iy + 2, Math.max(1, width - 2), Math.max(1, height - 4));
        } else {
            // Standard cyan blaster
            g.setColor(Color.CYAN);
            g.fillOval(ix, iy, width, height);
        }
    }

    public boolean isOffScreen() {
        return y + height < 0 || y > 620 || x < -20 || x > 820;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public boolean hasHit(Object target) {
        return hitTargets.contains(target);
    }

    public void recordHit(Object target) {
        hitTargets.add(target);
    }

    public boolean isPiercing() {
        return piercing;
    }

    public void setPiercing(boolean piercing) {
        this.piercing = piercing;
    }

    public boolean isLaser() {
        return laser;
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

    public int getSpeed() {
        return (int) Math.round(speed);
    }
}
