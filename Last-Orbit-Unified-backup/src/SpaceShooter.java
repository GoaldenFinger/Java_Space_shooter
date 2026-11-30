import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class SpaceShooter {
    public static void main(String[] args) {
        System.out.println("[DIAGNOSTIC] SpaceShooter main entry called.");

        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("LAST ORBIT");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            GamePanel panel = new GamePanel();
            panel.setPreferredSize(new Dimension(800, 600));

            window.add(panel);
            window.setResizable(false);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);

            panel.requestFocusInWindow();

            // Diagnostic logging (JFrame visibility, size, location, and GamePanel dimensions)
            System.out.println("[DIAGNOSTIC] Event Dispatch Thread: " + SwingUtilities.isEventDispatchThread());
            System.out.println("[DIAGNOSTIC] JFrame title: '" + window.getTitle() + "'");
            System.out.println("[DIAGNOSTIC] JFrame isVisible: " + window.isVisible());
            System.out.println("[DIAGNOSTIC] JFrame size: " + window.getWidth() + "x" + window.getHeight());
            System.out.println("[DIAGNOSTIC] JFrame location: (" + window.getX() + ", " + window.getY() + ")");
            System.out.println("[DIAGNOSTIC] GamePanel dimensions: " + panel.getWidth() + "x" + panel.getHeight());
            System.out.println("[DIAGNOSTIC] GamePanel preferredSize: " + panel.getPreferredSize().width + "x" + panel.getPreferredSize().height);
            System.out.println("[DIAGNOSTIC] GamePanel isFocusable: " + panel.isFocusable());
        });
    }
}
