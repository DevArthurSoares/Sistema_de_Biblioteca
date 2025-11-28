import javax.swing.SwingUtilities;
import View.TelaLoginView;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TelaLoginView login = new TelaLoginView();
            login.setVisible(true);
        });
    }
}