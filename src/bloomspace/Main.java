package bloomspace;

import bloomspace.view.MenuUtamaFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;


public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Tetap gunakan default Swing Look & Feel bila system L&F gagal dimuat.
        }

        SwingUtilities.invokeLater(() -> {
            MenuUtamaFrame beranda = new MenuUtamaFrame();
            beranda.setVisible(true);
        });
    }
}
