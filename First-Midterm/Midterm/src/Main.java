import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { //main method that starts the application
            new Window().setVisible(true);
        });
    }
}