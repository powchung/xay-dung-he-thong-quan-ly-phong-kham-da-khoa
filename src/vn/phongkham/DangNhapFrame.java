package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class DangNhapFrame extends JFrame {

    private static final String FONT_CHU = "Times New Roman";
    private static final Color MAU_TEN_TRUONG = new Color(0xE0, 0x00, 0x00);
    private static final Color MAU_KHOA = new Color(0xC2, 0x3E, 0x73);
    private static final Color MAU_BAI_TAP = new Color(0x39, 0x60, 0x00);
    private static final Color MAU_PHONG_KHAM = new Color(0x1E, 0x3B, 0x2F);
    private static final String TEN_TRUONG =
            "HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG CƠ SỞ TẠI TP.HCM";
    private static final String TEN_KHOA = "KHOA CÔNG NGHỆ THÔNG TIN 2";
    private static final String TEN_DE_TAI =
            "XÂY DỰNG HỆ THỐNG QUẢN LÝ PHÒNG KHÁM ĐA KHOA";
    private static final String TEN_GIANG_VIEN = "NGUYỄN THỊ TUYẾT HẢI";
    private static final String MA_NHOM = "N24DCAT003";
    private static final String TRANG_BIA = "trangBia";
    private static final String FORM_DANG_NHAP = "formDangNhap";

    private final JTextField txtTaiKhoan = new JTextField();
    private final JPasswordField txtMatKhau = new JPasswordField();
    private final JLabel lblLoi = new JLabel(" ");
    private final TaiKhoanDAO dao = new TaiKhoanDAO();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private JPanel lopPhuTrangBia;
    private JPanel lopPhuDangNhap;
    private JLabel lblTieuDeDangNhap;
    private JLabel lblTieuDePhongKham;
    private JLabel lblTenDangNhap;
    private JLabel lblMatKhau;
    private JButton btnDangNhap;

    public DangNhapFrame() {
        setTitle("Đăng nhập - Quản lý phòng khám đa khoa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 470);
        setMinimumSize(new Dimension(720, 470));
        setLocationRelativeTo(null);
        txtTaiKhoan.setFont(fontChu(Font.PLAIN, 18f));
        txtMatKhau.setFont(fontChu(Font.PLAIN, 18f));

        java.net.URL imageUrl = DangNhapFrame.class.getResource(
                "/vn/phongkham/resources/login-background-floral.png");
        if (imageUrl == null) {
            throw new IllegalStateException("Không tìm thấy ảnh nền đăng nhập.");
        }
        ImageIcon background = new ImageIcon(imageUrl);
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image image = background.getImage();
                double scale = Math.max(
                        (double) getWidth() / image.getWidth(this),
                        (double) getHeight() / image.getHeight(this));
                int width = (int) (image.getWidth(this) * scale);
                int height = (int) (image.getHeight(this) * scale);
                g.drawImage(image, (getWidth() - width) / 2,
                        (getHeight() - height) / 2, width, height, this);
            }
        };
        GiaoDien.nenTrang(root);

        cards.setOpaque(false);
        cards.add(taoTrangBia(), TRANG_BIA);
        cards.add(taoFormDangNhap(), FORM_DANG_NHAP);
        GridBagConstraints cardsConstraints = new GridBagConstraints();
        cardsConstraints.fill = GridBagConstraints.BOTH;
        cardsConstraints.weightx = 1;
        cardsConstraints.weighty = 1;
        root.add(cards, cardsConstraints);
        add(root);
        addWindowStateListener(e -> capNhatKichThuocLopPhu(
                (e.getNewState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH));
        txtMatKhau.addActionListener(e -> dangNhap());
    }

    private JPanel taoTrangBia() {
        JPanel bia = taoLopPhu(GiaoDien.bieuTuong("login-cover-ptit.png"));
        lopPhuTrangBia = bia;
        /*
        bia.add(Box.createVerticalGlue());
        bia.add(nhanCanGiua(TEN_TRUONG, fontChu(Font.BOLD, 16f), MAU_TEN_TRUONG));
        bia.add(nhanCanGiua(TEN_KHOA, fontChu(Font.BOLD, 16f), MAU_KHOA));
        bia.add(Box.createRigidArea(new Dimension(0, 8)));
        bia.add(nhanCanGiua("BÀI TẬP LỚN CUỐI MÔN",
                fontChu(Font.BOLD, 32f), MAU_BAI_TAP));
        bia.add(Box.createRigidArea(new Dimension(0, 8)));

        Font thongTinFont = fontChu(Font.BOLD, 18f);
        String deTaiHtml = "<html><div align='center'>Đề tài: "
                + TEN_DE_TAI.replace(" QUẢN LÝ ", " QUẢN LÝ<br>")
                + "</div></html>";
        bia.add(nhanCanGiua(deTaiHtml, thongTinFont, GiaoDien.MUTED));
        bia.add(nhanCanGiua("Giáo viên hướng dẫn: " + TEN_GIANG_VIEN,
                thongTinFont, GiaoDien.MUTED));
        bia.add(nhanCanGiua("Mã nhóm: " + MA_NHOM, thongTinFont, GiaoDien.MUTED));
        bia.add(Box.createRigidArea(new Dimension(0, 70)));
        */

        JPanel chucNang = new JPanel(new BorderLayout());
        chucNang.setOpaque(false);
        chucNang.setAlignmentX(CENTER_ALIGNMENT);
        Dimension kichThuocChucNang = new Dimension(320, 46);
        chucNang.setPreferredSize(kichThuocChucNang);
        chucNang.setMinimumSize(kichThuocChucNang);
        chucNang.setMaximumSize(kichThuocChucNang);

        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        hangNut.setOpaque(false);
        JButton btnMoDangNhap = taoNut("ĐĂNG NHẬP HỆ THỐNG",
                GiaoDien.PAPER, new Dimension(270, 26));
        btnMoDangNhap.addActionListener(e -> cardLayout.show(cards, FORM_DANG_NHAP));
        hangNut.add(btnMoDangNhap);
        chucNang.add(hangNut, BorderLayout.CENTER);

        bia.add(Box.createVerticalGlue());
        bia.add(chucNang);
        return taoKhungLopPhu(bia);
    }

    private JPanel taoFormDangNhap() {
        JPanel panel = taoLopPhu();
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x28, 0x7A, 0x74), 3),
                BorderFactory.createEmptyBorder(34, 32, 10, 32)));
        lopPhuDangNhap = panel;
        panel.add(Box.createVerticalGlue());

        lblTieuDeDangNhap = nhanCanGiua("ĐĂNG NHẬP HỆ THỐNG",
                fontChu(Font.BOLD, 32f), MAU_BAI_TAP);
        panel.add(lblTieuDeDangNhap);
        panel.add(Box.createRigidArea(new Dimension(0, 4)));
        lblTieuDePhongKham = nhanCanGiua("PHÒNG KHÁM ĐA KHOA",
                fontChu(Font.BOLD, 18f), MAU_PHONG_KHAM);
        panel.add(lblTieuDePhongKham);
        panel.add(Box.createRigidArea(new Dimension(0, 52)));

        JPanel form = new JPanel(new GridBagLayout());
        GiaoDien.nenTrang(form);
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        lblTenDangNhap = nhan("Tên đăng nhập");
        form.add(lblTenDangNhap, gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(txtTaiKhoan, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        lblMatKhau = nhan("Mật khẩu");
        form.add(lblMatKhau, gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(txtMatKhau, gbc);

        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(Box.createRigidArea(new Dimension(0, 48)), gbc);

        JPanel hangNut = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        hangNut.setOpaque(false);
        JButton btnQuayLai = taoNut("", GiaoDien.PAPER, new Dimension(48, 44));
        btnQuayLai.setIcon(GiaoDien.bieuTuong("icon-quay-lai.png"));
        btnQuayLai.setToolTipText("Quay lại");
        btnQuayLai.getAccessibleContext().setAccessibleName("Quay lại");
        btnQuayLai.addActionListener(e -> cardLayout.show(cards, TRANG_BIA));
        hangNut.add(btnQuayLai);

        btnDangNhap = taoNut("Đăng nhập",
                new Color(0x28, 0x7A, 0x74), new Dimension(220, 44));
        btnDangNhap.setBorder(BorderFactory.createLineBorder(
                new Color(0x28, 0x7A, 0x74), 1));
        hangNut.add(btnDangNhap);
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(24, 0, 0, 0);
        form.add(hangNut, gbc);
        btnDangNhap.addActionListener(e -> dangNhap());

        lblLoi.setForeground(new Color(0xA4, 0x3A, 0x24));
        lblLoi.setFont(fontChu(Font.PLAIN, 14f));
        lblLoi.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridy = 6;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(lblLoi, gbc);

        form.setAlignmentX(CENTER_ALIGNMENT);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                form.getPreferredSize().height));
        panel.add(form);
        panel.add(Box.createVerticalGlue());
        capNhatCoChu(false);
        return taoKhungLopPhu(panel);
    }

    private JPanel taoKhungLopPhu(JPanel lopPhu) {
        JPanel khung = new JPanel(new GridBagLayout());
        khung.setOpaque(false);
        khung.add(lopPhu, new GridBagConstraints());
        return khung;
    }

    private JPanel taoLopPhu() {
        return taoLopPhu(null);
    }

    private JPanel taoLopPhu(ImageIcon anhNen) {
        Color nenPhu = new Color(
                GiaoDien.PAPER.getRed(),
                GiaoDien.PAPER.getGreen(),
                GiaoDien.PAPER.getBlue(),
                230);
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(nenPhu);
                g2.fillRect(0, 0, getWidth(), getHeight());
                if (anhNen != null) {
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.setRenderingHint(RenderingHints.KEY_RENDERING,
                            RenderingHints.VALUE_RENDER_QUALITY);
                    g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,
                            RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
                    g2.drawImage(anhNen.getImage(), 0, 0,
                            getWidth(), getHeight(), this);
                }
                g2.dispose();
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        GiaoDien.nenTrang(panel);
        Dimension kichThuocBangPhu = new Dimension(660, 410);
        panel.setPreferredSize(kichThuocBangPhu);
        panel.setMinimumSize(kichThuocBangPhu);
        panel.setMaximumSize(kichThuocBangPhu);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x28, 0x7A, 0x74), 3),
                BorderFactory.createEmptyBorder(22, 32, 22, 32)));
        return panel;
    }

    private void capNhatKichThuocLopPhu(boolean phongTo) {
        Dimension kichThuoc = phongTo
                ? new Dimension(820, 510)
                : new Dimension(660, 410);
        lopPhuTrangBia.setPreferredSize(kichThuoc);
        lopPhuTrangBia.setMinimumSize(kichThuoc);
        lopPhuTrangBia.setMaximumSize(kichThuoc);
        lopPhuDangNhap.setPreferredSize(kichThuoc);
        lopPhuDangNhap.setMinimumSize(kichThuoc);
        lopPhuDangNhap.setMaximumSize(kichThuoc);
        capNhatCoChu(phongTo);
        cards.revalidate();
        cards.repaint();
    }

    private void capNhatCoChu(boolean phongTo) {
        float coChuNoiDung = phongTo ? 18f : 16f;
        txtTaiKhoan.setFont(fontChu(Font.PLAIN, coChuNoiDung));
        txtMatKhau.setFont(fontChu(Font.PLAIN, coChuNoiDung));
        lblTenDangNhap.setFont(fontChu(Font.PLAIN, coChuNoiDung));
        lblMatKhau.setFont(fontChu(Font.PLAIN, coChuNoiDung));
        lblTieuDeDangNhap.setFont(fontChu(Font.BOLD, phongTo ? 32f : 28f));
        lblTieuDePhongKham.setFont(fontChu(Font.BOLD, phongTo ? 18f : 16f));
        btnDangNhap.setFont(fontChu(Font.BOLD, coChuNoiDung));
        lblLoi.setFont(fontChu(Font.PLAIN, phongTo ? 14f : 12f));
    }

    private JLabel nhanCanGiua(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(CENTER_ALIGNMENT);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private Font fontChu(int style, float size) {
        return new Font(FONT_CHU, Font.PLAIN, 12).deriveFont(style, size);
    }

    private JButton taoNut(String text, Color background, Dimension size) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(Color.BLACK);
        button.setFont(fontChu(Font.BOLD, 16f));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
        return button;
    }

    private JLabel nhan(String text) {
        JLabel label = new JLabel(text);
        label.setFont(fontChu(Font.PLAIN, 16f));
        label.setForeground(GiaoDien.MUTED);
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void dangNhap() {
        String tk = txtTaiKhoan.getText().trim();
        String mk = new String(txtMatKhau.getPassword());
        if (tk.isEmpty() || mk.isEmpty()) {
            lblLoi.setText("Nhập đủ tên đăng nhập và mật khẩu.");
            return;
        }
        try {
            NguoiDung nd = dao.dangNhap(tk, mk);
            if (nd == null) {
                lblLoi.setText("Sai tài khoản hoặc mật khẩu.");
                return;
            }
            dispose();
            new MainFrame(nd).setVisible(true);
        } catch (Exception ex) {
            lblLoi.setText("Lỗi kết nối: " + ex.getMessage());
        }
    }
}
