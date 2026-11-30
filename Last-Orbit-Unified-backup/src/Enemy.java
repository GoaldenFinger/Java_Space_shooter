import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Random;

public class Enemy {
    private int x;
    private int y;
    private final int width = 32;
    private final int height = 28;
    private final int speed = 3;

    private static final Random random = new Random();
    private static final BasicStroke STROKE = new BasicStroke(3);

    public Enemy(int panelWidth) {
        int effectiveWidth = panelWidth > width ? panelWidth : 800;
        this.x = random.nextInt(Math.max(1, effectiveWidth - width));
        this.y = 0;
    }

    public Enemy(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    public void move() {
        y += speed;
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();

        // Scale drawing to match the enemy's dimensions
        double scaleX = width / 54.0;
        double scaleY = height / 48.0;

        g2.translate(x, y);
        g2.scale(scaleX, scaleY);

        g2.setStroke(STROKE);

        // Head
        g2.setColor(new Color(35, 35, 40));
        g2.fillOval(10, 5, 34, 30);

        // Body
        g2.fillOval(7, 23, 40, 22);

        // Horns
        int[] leftHornX = {13, 3, 15};
        int[] leftHornY = {12, 0, 17};
        g2.fillPolygon(leftHornX, leftHornY, 3);

        int[] rightHornX = {40, 51, 39};
        int[] rightHornY = {12, 0, 17};
        g2.fillPolygon(rightHornX, rightHornY, 3);

        // Glowing red eyes
        g2.setColor(Color.RED);
        g2.fillOval(17, 16, 6, 6);
        g2.fillOval(32, 16, 6, 6);

        // Mouth
        g2.setColor(Color.YELLOW);
        g2.drawLine(20, 31, 34, 31);

        g2.dispose();
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getSpeed() {
        return speed;
    }
}
