package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;

public class MainFrame extends JFrame {

    private final JTabbedPane tabs = new JTabbedPane();
    private final List<String> bieuTuongTabs = new ArrayList<String>();
    private final Map<Component, Font> phongChuGoc = new IdentityHashMap<Component, Font>();
    private final Map<Component, Icon> bieuTuongGoc = new IdentityHashMap<Component, Icon>();
    private final Map<AbstractButton, Integer> khoangIconGoc =
            new IdentityHashMap<AbstractButton, Integer>();
    private final Map<JTable, Integer> chieuCaoHangGoc = new IdentityHashMap<JTable, Integer>();
    private final Map<JTableHeader, Font> phongChuTieuDeBangGoc =
            new IdentityHashMap<JTableHeader, Font>();
    public MainFrame(NguoiDung nd) {
        setTitle("Quản lý phòng khám - " + nd.hoTen + " (" + nd.tenVaiTro + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1220, 800);
        setMinimumSize(new Dimension(1220, 800));
        setLocationRelativeTo(null);

        JPanel thanhTren = new JPanel(new BorderLayout());
        thanhTren.setBackground(GiaoDien.TEAL);
        thanhTren.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel ten = new JLabel("Xin chào, " + nd.hoTen + " (" + nd.tenVaiTro + ")");
        ten.setForeground(Color.WHITE);
        ten.setFont(GiaoDien.THUONG);
        thanhTren.add(ten, BorderLayout.WEST);

        JButton thoat = GiaoDien.nut("Đăng xuất", "icon-dang-xuat.png");
        thoat.addActionListener(e -> {
            dispose();
            new DangNhapFrame().setVisible(true);
        });
        thanhTren.add(thoat, BorderLayout.EAST);

        if (nd.laLeTan() || nd.laQuanTri()) {
            themTab("Bệnh nhân", "icon-benh-nhan.png", new BenhNhanPanel(nd));
        }
        if (nd.laLeTan() || nd.laBacSi() || nd.laQuanTri()) {
            themTab("Lịch hẹn", "icon-lich-hen.png", new LichHenPanel(nd));
        }
        if (nd.laBacSi() || nd.laQuanTri()) {
            themTab("Khám bệnh", "icon-kham-benh.png", new KhamPanel(nd));
        }
        if (nd.laKeToan() || nd.laQuanTri()) {
            themTab("Thanh toán", "icon-thanh-toan.png", new ThanhToanPanel(nd));
        }
        if (nd.laKeToan() || nd.laQuanTri()) {
            themTab("Báo cáo", "icon-bao-cao.png", new BaoCaoPanel(nd));
        }
        add(thanhTren, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        ghiNhanKichThuocGoc(getContentPane());
        apDungKichThuocMacDinh();
    }

    private void themTab(String ten, String tenBieuTuong, JPanel noiDung) {
        tabs.addTab(ten, GiaoDien.bieuTuongNut(tenBieuTuong), noiDung);
        bieuTuongTabs.add(tenBieuTuong);
    }

    private void apDungKichThuocMacDinh() {
        float tiLe = 100f / 75f;
        for (Map.Entry<Component, Font> entry : phongChuGoc.entrySet()) {
            entry.getKey().setFont(entry.getValue().deriveFont(
                    entry.getValue().getSize2D() * tiLe));
        }
        for (Map.Entry<Component, Icon> entry : bieuTuongGoc.entrySet()) {
            Icon icon = phongToBieuTuong(entry.getValue(), tiLe);
            if (entry.getKey() instanceof AbstractButton) {
                ((AbstractButton) entry.getKey()).setIcon(icon);
            } else if (entry.getKey() instanceof JLabel) {
                ((JLabel) entry.getKey()).setIcon(icon);
            }
        }
        for (Map.Entry<AbstractButton, Integer> entry : khoangIconGoc.entrySet()) {
            entry.getKey().setIconTextGap(Math.round(entry.getValue() * tiLe));
        }
        for (Map.Entry<JTable, Integer> entry : chieuCaoHangGoc.entrySet()) {
            entry.getKey().setRowHeight(Math.round(entry.getValue() * tiLe));
        }
        for (Map.Entry<JTableHeader, Font> entry : phongChuTieuDeBangGoc.entrySet()) {
            entry.getKey().setFont(entry.getValue().deriveFont(
                    entry.getValue().getSize2D() * tiLe));
        }
        int kichThuocIcon = Math.round(20f * tiLe);
        for (int i = 0; i < bieuTuongTabs.size(); i++) {
            Image image = GiaoDien.bieuTuong(bieuTuongTabs.get(i)).getImage()
                    .getScaledInstance(kichThuocIcon, kichThuocIcon, Image.SCALE_SMOOTH);
            tabs.setIconAt(i, new ImageIcon(image));
        }
        tabs.revalidate();
        tabs.repaint();
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    private void ghiNhanKichThuocGoc(Component thanhPhan) {
        if (thanhPhan instanceof JTableHeader) {
            JTableHeader header = (JTableHeader) thanhPhan;
            if (header.getFont() != null) {
                phongChuTieuDeBangGoc.put(header, header.getFont());
            }
        } else {
            Font font = thanhPhan.getFont();
            if (font != null) {
                phongChuGoc.put(thanhPhan, font);
            }
        }
        if (thanhPhan instanceof AbstractButton) {
            AbstractButton nut = (AbstractButton) thanhPhan;
            khoangIconGoc.put(nut, nut.getIconTextGap());
            if (nut.getIcon() != null) {
                bieuTuongGoc.put(thanhPhan, nut.getIcon());
            }
        } else if (thanhPhan instanceof JLabel) {
            JLabel nhan = (JLabel) thanhPhan;
            if (nhan.getIcon() != null) {
                bieuTuongGoc.put(thanhPhan, nhan.getIcon());
            }
        }
        if (thanhPhan instanceof JTable) {
            JTable bang = (JTable) thanhPhan;
            chieuCaoHangGoc.put(bang, bang.getRowHeight());
            JTableHeader header = bang.getTableHeader();
            if (header != null && header.getFont() != null) {
                phongChuTieuDeBangGoc.put(header, header.getFont());
            }
        }
        if (thanhPhan instanceof Container) {
            for (Component con : ((Container) thanhPhan).getComponents()) {
                ghiNhanKichThuocGoc(con);
            }
        }
    }

    private Icon phongToBieuTuong(Icon icon, float tiLe) {
        if (!(icon instanceof ImageIcon)) {
            return icon;
        }
        ImageIcon imageIcon = (ImageIcon) icon;
        int width = Math.max(1, Math.round(imageIcon.getIconWidth() * tiLe));
        int height = Math.max(1, Math.round(imageIcon.getIconHeight() * tiLe));
        Image image = imageIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(image);
    }
}
