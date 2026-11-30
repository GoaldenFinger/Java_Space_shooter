import javax.swing.JFrame;

public class SpaceShooter {
    public static void main(String[] args) {
        JFrame window = new JFrame("LAST ORBIT");

        window.setSize(800, 600);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Gamepanel panel = new Gamepanel();
        window.add(panel);

        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }
}