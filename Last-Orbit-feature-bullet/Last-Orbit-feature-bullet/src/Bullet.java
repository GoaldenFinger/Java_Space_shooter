import java.awt.Graphics;
import java.awt.Color;
public class Bullet {

    private int x = 0;
    private int y = 0;
    private int width = 5;
    private int height = 15;
    private int speed = 10;
    public Bullet(int x, int y)
    {
        this.x = x;
        this.y = y;
    }
    public void draw(Graphics g)
    {
        g.setColor(Color.CYAN);
        g.fillOval(x, y, width, height);
    }
    public void move()
    {
        y -= speed;
    }
    public boolean isOffScreen()
    {
        return y + height < 0;
    }
    

    
}