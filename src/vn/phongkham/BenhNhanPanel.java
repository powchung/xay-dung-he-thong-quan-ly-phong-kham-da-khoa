package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class BenhNhanPanel extends JPanel {

    private final BenhNhanDAO dao = new BenhNhanDAO();
    private final List<BenhNhan> ds = new ArrayList<BenhNhan>();
    private final boolean quanTri;

    private final JTextField txtTim = new JTextField(20);
    private final JTable bang = GiaoDien.taoBang("Mã", "Họ tên", "Ngày sinh", "Giới tính",
            "Điện thoại", "CCCD", "Số BHYT", "Mức hưởng", "Trạng thái");

    private final JTextField txtHoTen = new JTextField();
    private final JTextField txtNgaySinh = new JTextField();
    private final JComboBox<String> cbGioiTinh = new JComboBox<String>(new String[] { "Nam", "Nữ", "Khác" });
    private final JTextField txtDienThoai = new JTextField();
    private final JTextField txtDiaChi = new JTextField();
    private final JTextField txtCCCD = new JTextField();
    private final JTextField txtBHYT = new JTextField();
    private final JTextField txtMucHuong = new JTextField("0");
    private final JTextField txtTienSu = new JTextField();
    private final JTextField txtDiUng = new JTextField();

    private int maDangChon = 0;

    public BenhNhanPanel(NguoiDung nd) {
        this.quanTri = nd.laQuanTri();
        setLayout(new BorderLayout(10, 10));
        GiaoDien.nenTrang(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        GiaoDien.nenTrang(tren);
        tren.add(GiaoDien.tieuDe("Hồ sơ bệnh nhân"));
        tren.add(Box.createRigidArea(new Dimension(24, 0)));
        tren.add(new JLabel(quanTri ? "Tìm theo tên / điện thoại / CCCD:"
                                    : "Tìm theo tên / điện thoại / CCCD (nhập đủ số):"));
        tren.add(txtTim);
        JButton btnTim = GiaoDien.nut("Tìm", "icon-tim-kiem.png");
        btnTim.addActionListener(e -> taiDuLieu(txtTim.getText()));
        JButton btnTatCa = GiaoDien.nut("Tất cả", "icon-tai-lai.png");
        btnTatCa.addActionListener(e -> {
            txtTim.setText("");
            taiDuLieu("");
        });
        tren.add(btnTim);
        tren.add(btnTatCa);
        add(tren, BorderLayout.NORTH);

        add(GiaoDien.cuon(bang), BorderLayout.CENTER);

        JPanel phai = new JPanel(new BorderLayout(0, 8));
        GiaoDien.nenTrang(phai);
        phai.setPreferredSize(new Dimension(370, 0));
        phai.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        GiaoDien.nenTrang(form);
        form.add(o("Họ tên (*)", txtHoTen));
        form.add(o("Ngày sinh (yyyy-MM-dd)", txtNgaySinh));
        form.add(o("Giới tính", cbGioiTinh));
        form.add(o("Điện thoại", txtDienThoai));
        form.add(o("Địa chỉ", txtDiaChi));
        form.add(o("Số CCCD", txtCCCD));
        form.add(o("Số BHYT", txtBHYT));
        form.add(o("Mức hưởng BHYT (%)", txtMucHuong));
        if (quanTri) {
            form.add(o("Tiền sử bệnh", txtTienSu));
            form.add(o("Dị ứng", txtDiUng));
        }

        JScrollPane cuonForm = new JScrollPane(form,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cuonForm.setBorder(BorderFactory.createEmptyBorder());
        cuonForm.getVerticalScrollBar().setUnitIncrement(16);
        phai.add(cuonForm, BorderLayout.CENTER);

        JPanel nut = new JPanel(new GridLayout(2, 2, 6, 6));
        GiaoDien.nenTrang(nut);
        JButton btnThem = GiaoDien.nut("Thêm mới", "icon-them-moi.png");
        JButton btnSua = GiaoDien.nut("Lưu thay đổi", "icon-luu.png");
        JButton btnNgung = GiaoDien.nut("Ngừng hoạt động", "icon-huy.png");
        JButton btnMoi = GiaoDien.nut("Làm trắng form", "icon-lam-trang.png");
        btnThem.addActionListener(e -> them());
        btnSua.addActionListener(e -> sua());
        btnNgung.addActionListener(e -> ngung());
        btnMoi.addActionListener(e -> lamTrang());
        nut.add(btnThem);
        nut.add(btnSua);
        nut.add(btnNgung);
        nut.add(btnMoi);
        phai.add(nut, BorderLayout.SOUTH);
        add(phai, BorderLayout.EAST);

        bang.getSelectionModel().addListSelectionListener(e -> {
            int dong = bang.getSelectedRow();
            if (dong >= 0 && dong < ds.size()) {
                dienForm(ds.get(dong));
            }
        });

        taiDuLieu("");
    }

    private JPanel o(String nhan, Component field) {
        JPanel p = new JPanel(new BorderLayout(0, 2)) {
            @Override
            public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        GiaoDien.nenTrang(p);
        JLabel lb = new JLabel(nhan);
        lb.setFont(GiaoDien.PHU);
        lb.setForeground(GiaoDien.MUTED);
        p.add(lb, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return p;
    }

    private void taiDuLieu(String tuKhoa) {
        try {
            ds.clear();
            ds.addAll(dao.timKiem(tuKhoa));
            GiaoDien.xoaBang(bang);
            for (BenhNhan b : ds) {
                GiaoDien.themDong(bang, b.maBN, b.hoTen, b.ngaySinh, b.gioiTinh, b.dienThoai,
                        b.soCCCD, b.soBHYT, String.format("%.0f%%", b.mucHuong), b.trangThai);
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void dienForm(BenhNhan b) {
        maDangChon = b.maBN;
        txtHoTen.setText(b.hoTen);
        txtNgaySinh.setText(b.ngaySinh);
        cbGioiTinh.setSelectedItem(b.gioiTinh == null ? "Nam" : b.gioiTinh);
        txtDienThoai.setText(b.dienThoai);
        txtDiaChi.setText(b.diaChi);
        txtCCCD.setText(b.soCCCD);
        txtBHYT.setText(b.soBHYT);
        txtMucHuong.setText(String.format("%.0f", b.mucHuong));
        txtTienSu.setText(b.tienSuBenh);
        txtDiUng.setText(b.diUng);
    }

    private void lamTrang() {
        maDangChon = 0;
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        txtDienThoai.setText("");
        txtDiaChi.setText("");
        txtCCCD.setText("");
        txtBHYT.setText("");
        txtMucHuong.setText("0");
        txtTienSu.setText("");
        txtDiUng.setText("");
        bang.clearSelection();
    }

    private BenhNhan docForm() {
        BenhNhan b = new BenhNhan();
        b.maBN = maDangChon;
        b.hoTen = txtHoTen.getText().trim();
        b.ngaySinh = txtNgaySinh.getText().trim();
        b.gioiTinh = (String) cbGioiTinh.getSelectedItem();
        b.dienThoai = txtDienThoai.getText().trim();
        b.diaChi = txtDiaChi.getText().trim();
        String cccd = txtCCCD.getText().trim();
        b.soCCCD = cccd.startsWith("*") ? "" : cccd;
        b.soBHYT = txtBHYT.getText().trim();
        try {
            b.mucHuong = Double.parseDouble(txtMucHuong.getText().trim());
        } catch (NumberFormatException e) {
            b.mucHuong = 0;
        }
        b.tienSuBenh = txtTienSu.getText().trim();
        b.diUng = txtDiUng.getText().trim();
        b.trangThai = "Hoạt động";
        return b;
    }

    private void them() {
        BenhNhan b = docForm();
        if (b.hoTen.isEmpty()) {
            GiaoDien.thongBao(this, "Nhập họ tên bệnh nhân.");
            return;
        }
        try {
            int ma = dao.them(b);
            GiaoDien.thongBao(this, "Đã thêm bệnh nhân, mã mới: " + ma);
            lamTrang();
            taiDuLieu(txtTim.getText());
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void sua() {
        if (maDangChon == 0) {
            GiaoDien.thongBao(this, "Chọn một bệnh nhân trong bảng trước.");
            return;
        }
        BenhNhan b = docForm();
        if (b.hoTen.isEmpty()) {
            GiaoDien.thongBao(this, "Họ tên không được để trống.");
            return;
        }
        try {
            dao.sua(b);
            GiaoDien.thongBao(this, "Đã lưu thay đổi.");
            taiDuLieu(txtTim.getText());
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void ngung() {
        if (maDangChon == 0) {
            GiaoDien.thongBao(this, "Chọn một bệnh nhân trong bảng trước.");
            return;
        }
        int chon = JOptionPane.showConfirmDialog(this,
                "Bệnh nhân sẽ được đánh dấu ngừng hoạt động, không xoá khỏi hệ thống. Tiếp tục?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            dao.ngungHoatDong(maDangChon);
            GiaoDien.thongBao(this, "Đã chuyển sang trạng thái ngừng hoạt động.");
            taiDuLieu(txtTim.getText());
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }
}
