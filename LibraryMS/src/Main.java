import database.DBConnection;
import views.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        DBConnection.initDatabase();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException |
                     IllegalAccessException | UnsupportedLookAndFeelException e) {
                e.printStackTrace();
            }
            new MainFrame();
        });
    }
}
