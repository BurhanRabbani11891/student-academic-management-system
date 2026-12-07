
import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // REFACTORING: Create the GUI on Swing's Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            AppGUI window = new AppGUI();
            window.pack();
            window.setVisible(true);
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        });
    }
}
