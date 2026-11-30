import java.awt.Color;
import java.awt.Graphics;
public class player {
    int x = 375;
    int y = 500;
    int width = 40;
    int height = 40;
    int speed = 5;
    void draw(Graphics g){
        int[] xpoints = { x + width/2 , x , x + width};
        int[] ypoints = { y , y + height , y + height };
        g.setColor(new Color(50,150,255));
        g.setColor(Color.LIGHT_GRAY);
        int[] leftwingx = {x - 10, x , x };
        int[] leftwingy = {y + 25 , y + 15 , y + 35};
        g.fillPolygon(leftwingx,leftwingy,3); 
        int[] rightwingx = {x + width + 10, x + width, x + width };
        int[] rightwingy = {y + 25 , y + 15 , y + 35};
        g.fillPolygon(rightwingx,rightwingy,3);
        g.fillPolygon(xpoints , ypoints , 3 );
        g.setColor(Color.CYAN);
        g.fillOval(x + 15, y + 8, 10, 12);
        int[] leftFlamex = { x + 8 , x + 16 , x + 12};
        int[] leftFlamey = { y + height , y + height , y + height + 12};
        g.setColor(Color.ORANGE);
        g.fillPolygon(leftFlamex,leftFlamey,3);
        int[] rightFlamex = { x + 24, x + 32 , x + 28};
        int[] rightFlamey = { y + height , y + height , y + height + 12};
        g.fillPolygon(rightFlamex , rightFlamey , 3);
    }
    void moveRight(int panelwidth)
    {
        if ( x + width + 10 + speed > panelwidth)
        {
            return ;
        }
        else
        {
            x += speed;
        }
        
    }

    void moveLeft()
    {
        if ( x - 10 - speed < 0)
        {
            return;
        }
        else
        {
            x -= speed;
        }
        
    }
    void moveDown(int panelheight)
    {
        if (y + height + 12 + speed > panelheight)
        {
            return ;
        }
        else
        {
            y += speed;
        }
    }
    void moveUp()
    {
        if ( y - speed < 0)
        {
            return ;
        }
        else
        {
            y -= speed;
        }
    }
    

    
}
