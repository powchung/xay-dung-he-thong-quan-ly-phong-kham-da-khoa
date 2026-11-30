package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

public class ThanhToanPanel extends JPanel {

    private final HoaDonDAO dao = new HoaDonDAO();
    private final NguoiDung nguoiDung;
    private final List<PhieuKham> dsCho = new ArrayList<PhieuKham>();

    private final JTable bangCho = GiaoDien.taoBang("Mã phiếu", "Ngày khám", "Bệnh nhân", "Bác sĩ", "Số dịch vụ");
    private final JTable bangDa = GiaoDien.taoBang("Mã HĐ", "Ngày lập", "Bệnh nhân", "Nhân viên",
            "Tổng tiền", "BHYT trả", "Bệnh nhân trả", "Hình thức");

    private final JLabel lblDichVu = new JLabel("0 đ");
    private final JLabel lblThuoc = new JLabel("0 đ");
    private final JLabel lblTong = new JLabel("0 đ");
    private final JLabel lblMucHuong = new JLabel("0%");
    private final JLabel lblBHYT = new JLabel("0 đ");
    private final JLabel lblPhaiTra = new JLabel("0 đ");
    private final JLabel lblCCCD = new JLabel("—");

    private int maPhieuDangChon = 0;

    public ThanhToanPanel(NguoiDung nd) {
        this.nguoiDung = nd;
        setLayout(new BorderLayout(10, 10));
        GiaoDien.nenTrang(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        GiaoDien.nenTrang(tren);
        tren.add(GiaoDien.tieuDe("Thanh toán viện phí"));
        JButton btnTaiLai = GiaoDien.nut("Tải lại", "icon-tai-lai.png");
        btnTaiLai.addActionListener(e -> {
            taiDanhSach();
            lamMoiSoTien();
        });
        tren.add(btnTaiLai);

        add(tren, BorderLayout.NORTH);

        add(GiaoDien.cuon(bangCho), BorderLayout.CENTER);

        JPanel phai = new JPanel(new BorderLayout(0, 10));
        GiaoDien.nenTrang(phai);
        phai.setPreferredSize(new Dimension(330, 0));
        phai.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

        JPanel soTien = new JPanel();
        soTien.setLayout(new BoxLayout(soTien, BoxLayout.Y_AXIS));
        GiaoDien.nenTrang(soTien);
        soTien.add(nhan("Tiền dịch vụ"));
        soTien.add(lblDichVu);
        soTien.add(nhan("Tiền thuốc"));
        soTien.add(lblThuoc);
        soTien.add(nhan("Tổng tiền"));
        soTien.add(lblTong);
        soTien.add(nhan("Mức hưởng bảo hiểm"));
        soTien.add(lblMucHuong);
        soTien.add(nhan("Bảo hiểm chi trả"));
        soTien.add(lblBHYT);

        JScrollPane cuonSoTien = new JScrollPane(soTien,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        cuonSoTien.setBorder(BorderFactory.createEmptyBorder());
        cuonSoTien.getViewport().setBackground(GiaoDien.PAPER);
        phai.add(cuonSoTien, BorderLayout.CENTER);

        JPanel phanChotTien = new JPanel();
        phanChotTien.setLayout(new BoxLayout(phanChotTien, BoxLayout.Y_AXIS));
        GiaoDien.nenTrang(phanChotTien);
        phanChotTien.add(nhan("Bệnh nhân phải trả"));
        lblPhaiTra.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblPhaiTra.setForeground(GiaoDien.TEAL);
        lblPhaiTra.setAlignmentX(LEFT_ALIGNMENT);
        phanChotTien.add(lblPhaiTra);
        phanChotTien.add(nhan("CCCD bệnh nhân"));
        phanChotTien.add(lblCCCD);

        JButton btnLap = GiaoDien.nut("Lập hoá đơn", "icon-thanh-toan.png");
        btnLap.addActionListener(e -> lapHoaDon());
        btnLap.setAlignmentX(LEFT_ALIGNMENT);
        phanChotTien.add(btnLap);
        phai.add(phanChotTien, BorderLayout.SOUTH);

        add(phai, BorderLayout.EAST);

        JPanel duoi = new JPanel(new BorderLayout());
        GiaoDien.nenTrang(duoi);
        duoi.setPreferredSize(new Dimension(0, 230));
        JLabel nhanBang = new JLabel("Hoá đơn đã lập");
        nhanBang.setFont(GiaoDien.THUONG);
        nhanBang.setForeground(GiaoDien.TEAL);
        duoi.add(nhanBang, BorderLayout.NORTH);
        duoi.add(GiaoDien.cuon(bangDa), BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        
        bangCho.getSelectionModel().addListSelectionListener(e -> {
            int dong = bangCho.getSelectedRow();
            if (dong >= 0 && dong < dsCho.size()) {
                maPhieuDangChon = dsCho.get(dong).maPhieuKham;
                tinhTien();
                hienCCCD(dsCho.get(dong).maBN);
            }
        });

        taiDanhSach();
    }

    private JLabel nhan(String text) {
        JLabel lb = new JLabel(text);
        lb.setFont(GiaoDien.PHU);
        lb.setForeground(GiaoDien.MUTED);
        return lb;
    }

    private String tien(double v) {
        return String.format("%,.0f đ", v);
    }

    private void taiDanhSach() {
        try {
            dsCho.clear();
            dsCho.addAll(dao.chuaThanhToan());
            GiaoDien.xoaBang(bangCho);
            for (PhieuKham p : dsCho) {
                GiaoDien.themDong(bangCho, p.maPhieuKham, p.ngayKham, p.tenBenhNhan, p.tenBacSi, p.soDichVu);
            }
            GiaoDien.xoaBang(bangDa);
            for (HoaDon h : dao.daLap()) {
                GiaoDien.themDong(bangDa, h.maHoaDon, h.ngayLap, h.tenBenhNhan, h.tenNhanVien,
                        tien(h.tongTien), tien(h.bhytTra), tien(h.benhNhanTra), h.hinhThucTT);
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void lamMoiSoTien() {
        maPhieuDangChon = 0;
        lblDichVu.setText("0 đ");
        lblThuoc.setText("0 đ");
        lblTong.setText("0 đ");
        lblMucHuong.setText("0%");
        lblBHYT.setText("0 đ");
        lblPhaiTra.setText("0 đ");
        lblCCCD.setText("—");
    }

    private void tinhTien() {
        try {
            double[] t = dao.tamTinh(maPhieuDangChon);
            lblDichVu.setText(tien(t[0]));
            lblThuoc.setText(tien(t[1]));
            lblTong.setText(tien(t[2]));
            lblMucHuong.setText(String.format("%.0f%%", t[3]));
            lblBHYT.setText(tien(t[4]));
            lblPhaiTra.setText(tien(t[5]));
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void hienCCCD(int maBN) {
        try {
            lblCCCD.setText(dao.cccdGiaiMa(maBN));
        } catch (Exception ex) {
            lblCCCD.setText("(bị từ chối)");
        }
    }

    private void lapHoaDon() {
        if (maPhieuDangChon == 0) {
            GiaoDien.thongBao(this, "Chọn một phiếu khám chưa thanh toán.");
            return;
        }
        try {
            dao.lapHoaDon(maPhieuDangChon, nguoiDung.maNV);
            GiaoDien.thongBao(this, "Đã lập hoá đơn cho phiếu khám " + maPhieuDangChon);
            taiDanhSach();
            lamMoiSoTien();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }
}
