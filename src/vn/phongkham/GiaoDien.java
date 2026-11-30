package vn.phongkham;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class GiaoDien {

    public static final Color TEAL = new Color(0x0D, 0x5B, 0x4E);
    public static final Color OCHRE = new Color(0xB9, 0x8A, 0x2F);
    public static final Color PAPER = new Color(0xF5, 0xF1, 0xE8);
    public static final Color INK = new Color(0x1B, 0x1A, 0x16);
    public static final Color MUTED = new Color(0x6E, 0x67, 0x5A);

    public static final Font TIEU_DE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font PHU = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font THUONG = new Font("Segoe UI", Font.PLAIN, 14);

    private GiaoDien() {
    }

    public static JTable taoBang(String... cot) {
        DefaultTableModel model = new DefaultTableModel(cot, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getFont());
        return table;
    }

    public static JScrollPane cuon(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0xD8, 0xCF, 0xBC)));
        return sp;
    }

    public static void xoaBang(JTable table) {
        ((DefaultTableModel) table.getModel()).setRowCount(0);
    }

    public static void themDong(JTable table, Object... giaTri) {
        ((DefaultTableModel) table.getModel()).addRow(giaTri);
    }

    public static JLabel tieuDe(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(TIEU_DE);
        lb.setForeground(TEAL);
        return lb;
    }

    public static ImageIcon bieuTuong(String tenTep) {
        java.net.URL resource = GiaoDien.class.getResource(
                "/vn/phongkham/resources/" + tenTep);
        if (resource == null) {
            throw new IllegalStateException("Không tìm thấy biểu tượng: " + tenTep);
        }
        return new ImageIcon(resource);
    }

    public static ImageIcon bieuTuongNut(String tenTep) {
        Image image = bieuTuong(tenTep).getImage().getScaledInstance(
                20, 20, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }

    public static JButton nut(String text, String tenBieuTuong) {
        JButton button = new JButton(text, bieuTuongNut(tenBieuTuong));
        button.setIconTextGap(6);
        return button;
    }

    public static void loi(Component cha, Exception e) {
        JOptionPane.showMessageDialog(cha, e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void thongBao(Component cha, String text) {
        JOptionPane.showMessageDialog(cha, text, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void nenTrang(JComponent c) {
        c.setBackground(PAPER);
    }
}
