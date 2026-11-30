import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public class Player {
    private int x = 375;
    private int y = 500;
    private final int width = 40;
    private final int height = 40;
    private final int speed = 5;

    // Visual effect states
    private boolean shieldActive = false;
    private int invulnerableTicks = 0;
    private int shieldPulse = 0;

    public Player() {
        this.x = 375;
        this.y = 500;
    }

    public Player(int startX, int startY) {
        this.x = startX;
        this.y = startY;
    }

    public void update() {
        if (invulnerableTicks > 0) {
            invulnerableTicks--;
        }
        if (shieldActive) {
            shieldPulse = (shieldPulse + 1) % 30;
        }
    }

    public void draw(Graphics g) {
        // Visual feedback when damaged (flicker during invulnerability)
        if (invulnerableTicks > 0 && (invulnerableTicks % 4 < 2)) {
            // Skip draw frame to create flicker effect
            drawShieldIfActive(g);
            return;
        }

        // --- Original Spaceship Graphics ---
        int[] xpoints = { x + width / 2, x, x + width };
        int[] ypoints = { y, y + height, y + height };
        g.setColor(new Color(50, 150, 255));
        g.setColor(Color.LIGHT_GRAY);
        int[] leftwingx = { x - 10, x, x };
        int[] leftwingy = { y + 25, y + 15, y + 35 };
        g.fillPolygon(leftwingx, leftwingy, 3);
        int[] rightwingx = { x + width + 10, x + width, x + width };
        int[] rightwingy = { y + 25, y + 15, y + 35 };
        g.fillPolygon(rightwingx, rightwingy, 3);
        g.fillPolygon(xpoints, ypoints, 3);
        g.setColor(Color.CYAN);
        g.fillOval(x + 15, y + 8, 10, 12);
        int[] leftFlamex = { x + 8, x + 16, x + 12 };
        int[] leftFlamey = { y + height, y + height, y + height + 12 };
        g.setColor(Color.ORANGE);
        g.fillPolygon(leftFlamex, leftFlamey, 3);
        int[] rightFlamex = { x + 24, x + 32, x + 28 };
        int[] rightFlamey = { y + height, y + height, y + height + 12 };
        g.fillPolygon(rightFlamex, rightFlamey, 3);

        // --- Shield Visual Effect ---
        drawShieldIfActive(g);
    }

    private void drawShieldIfActive(Graphics g) {
        if (shieldActive) {
            int cx = x + width / 2;
            int cy = y + height / 2;
            int r = 32 + (shieldPulse < 15 ? 1 : 0);

            g.setColor(new Color(0, 220, 255));
            g.drawOval(cx - r, cy - r, r * 2, r * 2);
            g.drawOval(cx - r + 1, cy - r + 1, (r - 1) * 2, (r - 1) * 2);

            // Cross node highlights
            g.setColor(Color.WHITE);
            g.fillRect(cx - r - 1, cy - 2, 3, 5);
            g.fillRect(cx + r - 2, cy - 2, 3, 5);
            g.fillRect(cx - 2, cy - r - 1, 5, 3);
            g.fillRect(cx - 2, cy + r - 2, 5, 3);
        }
    }

    public void moveRight(int panelWidth) {
        if (x + width + 10 + speed > panelWidth) {
            return;
        }
        x += speed;
    }

    public void moveRight() {
        moveRight(800);
    }

    public void moveLeft() {
        if (x - 10 - speed < 0) {
            return;
        }
        x -= speed;
    }

    public void moveDown(int panelHeight) {
        if (y + height + 12 + speed > panelHeight) {
            return;
        }
        y += speed;
    }

    public void moveDown() {
        moveDown(600);
    }

    public void moveUp() {
        if (y - speed < 0) {
            return;
        }
        y -= speed;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isShieldActive() {
        return shieldActive;
    }

    public void setShieldActive(boolean shieldActive) {
        this.shieldActive = shieldActive;
    }

    public int getInvulnerableTicks() {
        return invulnerableTicks;
    }

    public void triggerDamageInvulnerability(int ticks) {
        this.invulnerableTicks = ticks;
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

    public void resetPosition(int startX, int startY) {
        this.x = startX;
        this.y = startY;
        this.shieldActive = false;
        this.invulnerableTicks = 0;
    }
}
