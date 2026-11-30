import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;

public class PowerUp {
    private int x;
    private int y;
    private final int width = 24;
    private final int height = 24;
    private final int speed = 2;
    private final PowerUpType type;
    private int pulseTick = 0;

    private static final Font POWERUP_FONT = new Font("Monospaced", Font.BOLD, 12);

    public PowerUp(int x, int y, PowerUpType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public void move() {
        y += speed;
        pulseTick = (pulseTick + 1) % 40;
    }

    public void draw(Graphics g) {
        Color baseColor = type.getColor();

        // Outer capsule background
        g.setColor(new Color(20, 25, 35));
        g.fillRoundRect(x, y, width, height, 8, 8);

        // Glowing border
        g.setColor(baseColor);
        g.drawRoundRect(x, y, width, height, 8, 8);
        if (pulseTick < 20) {
            g.drawRoundRect(x - 1, y - 1, width + 2, height + 2, 10, 10);
        }

        // Center icon/symbol
        g.setColor(baseColor);
        g.setFont(POWERUP_FONT);
        String symbol;
        switch (type) {
            case LASER:
                symbol = "L";
                break;
            case RAPID_FIRE:
                symbol = "R";
                break;
            case PIERCE_THROUGH:
                symbol = "P";
                break;
            case TRIPLE_SHOT:
                symbol = "3";
                break;
            case TEMPORARY_SHIELD:
                symbol = "S";
                break;
            case REVIVE:
                symbol = "+";
                break;
            default:
                symbol = "?";
        }

        FontMetrics fm = g.getFontMetrics();
        int sx = x + (width - fm.stringWidth(symbol)) / 2;
        int sy = y + (height - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(symbol, sx, sy);
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isOffScreen() {
        return y > 620;
    }

    public PowerUpType getType() {
        return type;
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
}
