package pomodoro;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing look and feel.
            }
            PomodoroAppFrame frame = new PomodoroAppFrame();
            frame.setVisible(true);
        });
    }
}
