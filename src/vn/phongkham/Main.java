package vn.phongkham;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Dùng giao diện mặc định của Java.");
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new DangNhapFrame().setVisible(true);
            }
        });
    }
}
