import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class EnemyBullet {
    private double x;
    private double y;
    private double dx;
    private double dy;
    private final int width = 8;
    private final int height = 8;
    private final double speed;

    public EnemyBullet(double startX, double startY, double targetX, double targetY, double bulletSpeed) {
        this.x = startX;
        this.y = startY;
        this.speed = bulletSpeed;

        double diffX = targetX - startX;
        double diffY = targetY - startY;
        double dist = Math.sqrt(diffX * diffX + diffY * diffY);

        if (dist > 0.001) {
            this.dx = (diffX / dist) * speed;
            this.dy = (diffY / dist) * speed;
        } else {
            this.dx = 0;
            this.dy = speed;
        }
    }

    public EnemyBullet(double startX, double startY, double dx, double dy) {
        this.x = startX;
        this.y = startY;
        this.dx = dx;
        this.dy = dy;
        this.speed = Math.sqrt(dx * dx + dy * dy);
    }

    public void move() {
        x += dx;
        y += dy;
    }

    public void draw(Graphics g) {
        int ix = (int) Math.round(x);
        int iy = (int) Math.round(y);

        // Glowing red/orange plasma projectile
        g.setColor(new Color(255, 60, 0));
        g.fillOval(ix - 1, iy - 1, width + 2, height + 2);

        g.setColor(new Color(255, 180, 0));
        g.fillOval(ix, iy, width, height);

        g.setColor(Color.WHITE);
        g.fillOval(ix + 2, iy + 2, width - 4, height - 4);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public boolean isOffScreen() {
        return x < -30 || x > 830 || y < -30 || y > 630;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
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
}
