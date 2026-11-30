package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.TableColumn;

public class KhamPanel extends JPanel {

    private final KhamDAO dao = new KhamDAO();
    private final BenhNhanDAO benhNhanDAO = new BenhNhanDAO();
    private final LichHenDAO lichHenDAO = new LichHenDAO();
    private final NguoiDung nguoiDung;

    private final List<PhieuKham> dsPhieu = new ArrayList<PhieuKham>();
    private final JTable bangPhieu;

    private final JTextField txtTrieuChung = new JTextField();
    private final JTextField txtChanDoan = new JTextField();
    private final JTextField txtKetLuan = new JTextField();

    private final JComboBox<DichVu> cbDichVu = new JComboBox<DichVu>();
    private final JTextField txtSoLuong = new JTextField("1", 4);
    private final JTable bangDichVu = GiaoDien.taoBang("Mã", "Tên dịch vụ", "Số lượng", "Đơn giá", "Thành tiền");

    private final JComboBox<Thuoc> cbThuoc = new JComboBox<Thuoc>();
    private final JTextField txtSoLuongThuoc = new JTextField("10", 4);
    private final JTextField txtLieuDung = new JTextField("Uống 1 viên x 2 lần/ngày sau ăn");
    private final JTable bangThuoc = GiaoDien.taoBang("Mã", "Tên thuốc", "SL", "ĐVT", "Đơn giá", "Thành tiền", "Liều dùng");

    private int maPhieuDangChon = 0;

    private final JLabel lblCanhBao = new JLabel("Chọn một phiếu khám để xem tiền sử và dị ứng.");

    public KhamPanel(NguoiDung nd) {
        this.nguoiDung = nd;
        this.bangPhieu = nd.laBacSi()
                ? GiaoDien.taoBang("Mã", "Ngày khám", "Bệnh nhân", "Chẩn đoán")
                : GiaoDien.taoBang("Mã", "Ngày khám", "Bệnh nhân", "Bác sĩ", "Chẩn đoán");
        this.bangPhieu.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        setLayout(new BorderLayout(10, 10));
        GiaoDien.nenTrang(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        GiaoDien.nenTrang(tren);
        tren.add(GiaoDien.tieuDe("Khám bệnh"));
        JButton btnTuLichHen = GiaoDien.nut("Tạo phiếu từ lịch hẹn", "icon-lich-hen.png");
        btnTuLichHen.addActionListener(e -> taoTuLichHen());
        JButton btnVangLai = GiaoDien.nut("Tiếp nhận vãng lai", "icon-benh-nhan.png");
        btnVangLai.addActionListener(e -> taoVangLai());
        JButton btnTaiLai = GiaoDien.nut("Tải lại", "icon-tai-lai.png");
        btnTaiLai.addActionListener(e -> taiDanhSach());
        tren.add(btnTuLichHen);
        tren.add(btnVangLai);
        tren.add(btnTaiLai);
        add(tren, BorderLayout.NORTH);

        JPanel trai = new JPanel(new BorderLayout());
        GiaoDien.nenTrang(trai);
        trai.add(GiaoDien.cuon(bangPhieu), BorderLayout.CENTER);
        trai.setMinimumSize(new Dimension(380, 0));

        JPanel phai = new JPanel(new BorderLayout(0, 8));
        GiaoDien.nenTrang(phai);
        phai.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JPanel chanDoan = new JPanel(new GridBagLayout());
        GiaoDien.nenTrang(chanDoan);

        GridBagConstraints gbcChanDoan = new GridBagConstraints();
        gbcChanDoan.gridx = 0;
        gbcChanDoan.weightx = 1;
        gbcChanDoan.fill = GridBagConstraints.HORIZONTAL;
        gbcChanDoan.anchor = GridBagConstraints.WEST;

        lblCanhBao.setFont(GiaoDien.PHU);
        lblCanhBao.setForeground(new java.awt.Color(0xA4, 0x3A, 0x24));
        JPanel hangCanhBao = new JPanel(new BorderLayout());
        hangCanhBao.setOpaque(false);
        hangCanhBao.setPreferredSize(new Dimension(500, 32));
        hangCanhBao.setMinimumSize(new Dimension(0, 32));
        hangCanhBao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        hangCanhBao.add(lblCanhBao, BorderLayout.CENTER);
        gbcChanDoan.gridy = 0;
        gbcChanDoan.insets = new Insets(0, 0, 8, 0);
        chanDoan.add(hangCanhBao, gbcChanDoan);

        gbcChanDoan.gridy = 1;
        gbcChanDoan.insets = new Insets(0, 0, 4, 0);
        chanDoan.add(nhan("Triệu chứng"), gbcChanDoan);
        gbcChanDoan.gridy = 2;
        gbcChanDoan.insets = new Insets(0, 0, 6, 0);
        chanDoan.add(txtTrieuChung, gbcChanDoan);

        gbcChanDoan.gridy = 3;
        gbcChanDoan.insets = new Insets(0, 0, 4, 0);
        chanDoan.add(nhan("Chẩn đoán"), gbcChanDoan);
        gbcChanDoan.gridy = 4;
        gbcChanDoan.insets = new Insets(0, 0, 6, 0);
        chanDoan.add(txtChanDoan, gbcChanDoan);

        gbcChanDoan.gridy = 5;
        gbcChanDoan.insets = new Insets(0, 0, 4, 0);
        chanDoan.add(nhan("Kết luận / lời dặn"), gbcChanDoan);
        gbcChanDoan.gridy = 6;
        gbcChanDoan.insets = new Insets(0, 0, 8, 0);
        chanDoan.add(txtKetLuan, gbcChanDoan);

        JButton btnLuu = GiaoDien.nut("Lưu chẩn đoán", "icon-luu.png");
        btnLuu.addActionListener(e -> luuChanDoan());
        gbcChanDoan.gridy = 7;
        gbcChanDoan.fill = GridBagConstraints.NONE;
        gbcChanDoan.anchor = GridBagConstraints.WEST;
        gbcChanDoan.insets = new Insets(0, 0, 0, 0);
        chanDoan.add(btnLuu, gbcChanDoan);
        phai.add(chanDoan, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Dịch vụ chỉ định", taoTabDichVu());
        tab.addTab("Đơn thuốc", taoTabThuoc());
        phai.add(tab, BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, trai, phai);
        split.setDividerLocation(420);
        add(split, BorderLayout.CENTER);

        
        bangPhieu.getSelectionModel().addListSelectionListener(e -> {
            int dong = bangPhieu.getSelectedRow();
            if (dong >= 0 && dong < dsPhieu.size()) {
                chonPhieu(dsPhieu.get(dong));
            }
        });

        taiDanhSach();
        taiDanhMuc();
    }

    private JLabel nhan(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(GiaoDien.PHU);
        lb.setForeground(GiaoDien.MUTED);
        lb.setAlignmentX(LEFT_ALIGNMENT);
        return lb;
    }

    private JPanel taoTabDichVu() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        GiaoDien.nenTrang(p);
        p.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));
        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        GiaoDien.nenTrang(tren);
        cbDichVu.setPreferredSize(new Dimension(300, 26));
        tren.add(cbDichVu);
        tren.add(new JLabel("SL:"));
        tren.add(txtSoLuong);
        JButton btnThem = GiaoDien.nut("Thêm", "icon-them-moi.png");
        btnThem.addActionListener(e -> themDichVu());
        JButton btnXoa = GiaoDien.nut("Xoá dòng", "icon-xoa.png");
        btnXoa.addActionListener(e -> xoaDichVu());
        tren.add(btnThem);
        tren.add(btnXoa);
        p.add(tren, BorderLayout.NORTH);
        p.add(GiaoDien.cuon(bangDichVu), BorderLayout.CENTER);
        return p;
    }

    private JPanel taoTabThuoc() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        GiaoDien.nenTrang(p);
        p.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));
        JPanel tren = new JPanel();
        tren.setLayout(new BoxLayout(tren, BoxLayout.X_AXIS));
        GiaoDien.nenTrang(tren);
        cbThuoc.setPreferredSize(new Dimension(260, 26));
        cbThuoc.setMinimumSize(new Dimension(120, 26));
        cbThuoc.setMaximumSize(new Dimension(260, 26));
        txtSoLuongThuoc.setPreferredSize(new Dimension(54, 26));
        txtSoLuongThuoc.setMinimumSize(new Dimension(48, 26));
        txtSoLuongThuoc.setMaximumSize(new Dimension(54, 26));
        txtLieuDung.setPreferredSize(new Dimension(200, 26));
        txtLieuDung.setMinimumSize(new Dimension(110, 26));
        txtLieuDung.setMaximumSize(new Dimension(200, 26));
        JButton btnKe = GiaoDien.nut("Kê thuốc", "icon-thuoc.png");
        btnKe.addActionListener(e -> keThuoc());
        btnKe.setMaximumSize(btnKe.getPreferredSize());

        JLabel lblSoLuong = new JLabel("SL:");
        lblSoLuong.setMaximumSize(lblSoLuong.getPreferredSize());
        JLabel lblLieuDung = new JLabel("Liều:");
        lblLieuDung.setMaximumSize(lblLieuDung.getPreferredSize());
        tren.setBorder(BorderFactory.createEmptyBorder(4, 3, 4, 3));
        tren.add(cbThuoc);
        tren.add(Box.createHorizontalStrut(6));
        tren.add(lblSoLuong);
        tren.add(Box.createHorizontalStrut(6));
        tren.add(txtSoLuongThuoc);
        tren.add(Box.createHorizontalStrut(6));
        tren.add(lblLieuDung);
        tren.add(Box.createHorizontalStrut(6));
        tren.add(txtLieuDung);
        tren.add(Box.createHorizontalStrut(6));
        tren.add(btnKe);
        tren.add(Box.createHorizontalGlue());
        p.add(tren, BorderLayout.NORTH);
        p.add(GiaoDien.cuon(bangThuoc), BorderLayout.CENTER);
        return p;
    }

    private void taiDanhSach() {
        try {
            dsPhieu.clear();
            dsPhieu.addAll(dao.danhSach());
            GiaoDien.xoaBang(bangPhieu);
            for (PhieuKham p : dsPhieu) {
                if (nguoiDung.laBacSi()) {
                    GiaoDien.themDong(bangPhieu, p.maPhieuKham, p.ngayKham, p.tenBenhNhan, p.chanDoan);
                } else {
                    GiaoDien.themDong(bangPhieu, p.maPhieuKham, p.ngayKham, p.tenBenhNhan,
                            p.tenBacSi, p.chanDoan);
                }
            }
            tuCanCotBangPhieu();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void tuCanCotBangPhieu() {
        FontMetrics metrics = bangPhieu.getFontMetrics(bangPhieu.getFont());
        float tiLeHienThi = 100f / 75f;
        for (int cot = 0; cot < bangPhieu.getColumnCount(); cot++) {
            TableColumn tableColumn = bangPhieu.getColumnModel().getColumn(cot);
            int width = Math.round(metrics.stringWidth(bangPhieu.getColumnName(cot)) * tiLeHienThi)
                    + bangPhieu.getIntercellSpacing().width + 20;
            for (int dong = 0; dong < bangPhieu.getRowCount(); dong++) {
                Object value = bangPhieu.getValueAt(dong, cot);
                if (value != null) {
                    width = Math.max(width, Math.round(
                            metrics.stringWidth(value.toString()) * tiLeHienThi)
                            + bangPhieu.getIntercellSpacing().width + 20);
                }
            }
            tableColumn.setPreferredWidth(Math.max(55, width));
        }
    }

    private void taiDanhMuc() {
        try {
            cbDichVu.removeAllItems();
            for (DichVu d : dao.danhMucDichVu()) {
                cbDichVu.addItem(d);
            }
            cbThuoc.removeAllItems();
            for (Thuoc t : dao.danhMucThuoc()) {
                cbThuoc.addItem(t);
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void chonPhieu(PhieuKham p) {
        maPhieuDangChon = p.maPhieuKham;
        txtTrieuChung.setText(p.trieuChung == null ? "" : p.trieuChung);
        txtChanDoan.setText(p.chanDoan == null ? "" : p.chanDoan);
        txtKetLuan.setText(p.ketLuan == null ? "" : p.ketLuan);

        StringBuilder cb = new StringBuilder();
        if (p.diUng != null && !p.diUng.isEmpty() && !"Không".equals(p.diUng)) {
            cb.append("Dị ứng: ").append(p.diUng).append("     ");
        }
        if (p.tienSuBenh != null && !p.tienSuBenh.isEmpty() && !"Không".equals(p.tienSuBenh)) {
            cb.append("Tiền sử: ").append(p.tienSuBenh);
        }
        lblCanhBao.setText(cb.length() == 0
                ? "Không có tiền sử hay dị ứng đáng chú ý."
                : cb.toString());
        lblCanhBao.setToolTipText(lblCanhBao.getText());

        taiChiTiet();
    }

    private void taiChiTiet() {
        if (maPhieuDangChon == 0) {
            return;
        }
        try {
            GiaoDien.xoaBang(bangDichVu);
            for (Object[] r : dao.chiTietDichVu(maPhieuDangChon)) {
                GiaoDien.themDong(bangDichVu, r);
            }
            GiaoDien.xoaBang(bangThuoc);
            for (Object[] r : dao.donThuoc(maPhieuDangChon)) {
                GiaoDien.themDong(bangThuoc, r);
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void taoTuLichHen() {
        try {
            List<LichHen> cho = lichHenDAO.choKham();
            if (cho.isEmpty()) {
                GiaoDien.thongBao(this, "Không có lịch hẹn nào đang chờ khám.");
                return;
            }
            JComboBox<LichHen> cb = new JComboBox<LichHen>();
            for (LichHen l : cho) {
                cb.addItem(l);
            }
            int chon = JOptionPane.showConfirmDialog(this, cb, "Chọn lịch hẹn để tạo phiếu khám",
                    JOptionPane.OK_CANCEL_OPTION);
            if (chon != JOptionPane.OK_OPTION) {
                return;
            }
            LichHen l = (LichHen) cb.getSelectedItem();
            int ma = dao.taoPhieuTuLichHen(l.maLichHen);
            GiaoDien.thongBao(this, "Đã tạo phiếu khám số " + ma);
            taiDanhSach();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void taoVangLai() {
        try {
            List<BenhNhan> dsBN = dao.danhSachBenhNhan();
            if (dsBN.isEmpty()) {
                GiaoDien.thongBao(this, "Chưa có bệnh nhân nào trong hệ thống.");
                return;
            }
            JComboBox<BenhNhan> cb = new JComboBox<BenhNhan>();
            for (BenhNhan b : dsBN) {
                cb.addItem(b);
            }
            int chon = JOptionPane.showConfirmDialog(this, cb, "Chọn bệnh nhân tiếp nhận trực tiếp",
                    JOptionPane.OK_CANCEL_OPTION);
            if (chon != JOptionPane.OK_OPTION) {
                return;
            }
            BenhNhan b = (BenhNhan) cb.getSelectedItem();
            int ma = dao.taoPhieuVangLai(b.maBN);
            GiaoDien.thongBao(this, "Đã tạo phiếu khám số " + ma);
            taiDanhSach();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void luuChanDoan() {
        if (maPhieuDangChon == 0) {
            GiaoDien.thongBao(this, "Chọn một phiếu khám trước.");
            return;
        }
        try {
            dao.capNhatChanDoan(maPhieuDangChon, txtTrieuChung.getText(), txtChanDoan.getText(),
                    txtKetLuan.getText());
            GiaoDien.thongBao(this, "Đã lưu chẩn đoán.");
            taiDanhSach();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void themDichVu() {
        if (maPhieuDangChon == 0) {
            GiaoDien.thongBao(this, "Chọn một phiếu khám trước.");
            return;
        }
        DichVu dv = (DichVu) cbDichVu.getSelectedItem();
        if (dv == null) {
            return;
        }
        try {
            int sl = Integer.parseInt(txtSoLuong.getText().trim());
            dao.themDichVu(maPhieuDangChon, dv.maDichVu, sl);
            taiChiTiet();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void xoaDichVu() {
        int dong = bangDichVu.getSelectedRow();
        if (maPhieuDangChon == 0 || dong < 0) {
            GiaoDien.thongBao(this, "Chọn một dòng dịch vụ trong bảng.");
            return;
        }
        try {
            int maDichVu = Integer.parseInt(String.valueOf(bangDichVu.getValueAt(dong, 0)));
            dao.xoaDichVu(maPhieuDangChon, maDichVu);
            taiChiTiet();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void keThuoc() {
        if (maPhieuDangChon == 0) {
            GiaoDien.thongBao(this, "Chọn một phiếu khám trước.");
            return;
        }
        Thuoc t = (Thuoc) cbThuoc.getSelectedItem();
        if (t == null) {
            return;
        }
        try {
            int sl = Integer.parseInt(txtSoLuongThuoc.getText().trim());
            dao.keThuoc(maPhieuDangChon, t.maThuoc, sl, txtLieuDung.getText());
            taiChiTiet();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }
}
