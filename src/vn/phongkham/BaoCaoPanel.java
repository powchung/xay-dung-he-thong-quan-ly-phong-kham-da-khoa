package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class BaoCaoPanel extends JPanel {

    private final ThongKeDAO dao = new ThongKeDAO();
    private final JTextField txtTu = new JTextField("2026-01-01", 10);
    private final JTextField txtDen = new JTextField("2026-01-31", 10);

    private final JTable bangNgay = GiaoDien.taoBang("Ngày", "Số hoá đơn", "Doanh thu", "Bảo hiểm trả", "Bệnh nhân trả");
    private final JTable bangBacSi = GiaoDien.taoBang("Bác sĩ", "Chuyên khoa", "Số phiếu", "Doanh thu");
    private final JTable bangDichVu = GiaoDien.taoBang("Dịch vụ", "Số lần chỉ định", "Doanh thu");

    public BaoCaoPanel(NguoiDung nd) {
        setLayout(new BorderLayout(10, 10));
        GiaoDien.nenTrang(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        GiaoDien.nenTrang(tren);
        tren.add(GiaoDien.tieuDe("Báo cáo"));
        tren.add(new JLabel("Từ ngày:"));
        tren.add(txtTu);
        tren.add(new JLabel("Đến ngày:"));
        tren.add(txtDen);
        JButton btnXem = GiaoDien.nut("Xem doanh thu", "icon-bao-cao.png");
        btnXem.addActionListener(e -> {
            taiDoanhThuNgay();
            taiTheoBacSi();
            taiTopDichVu();
        });
        tren.add(btnXem);
        /*
        JButton btnTatCa = GiaoDien.nut("Tải lại tất cả", "icon-tai-lai.png");
        btnTatCa.addActionListener(e -> taiTatCa());
        tren.add(btnTatCa);
        */
        add(tren, BorderLayout.NORTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Doanh thu theo ngày", GiaoDien.cuon(bangNgay));
        tab.addTab("Doanh thu theo bác sĩ", GiaoDien.cuon(bangBacSi));
        tab.addTab("Dịch vụ được chỉ định nhiều nhất", GiaoDien.cuon(bangDichVu));
        add(tab, BorderLayout.CENTER);

        taiTatCa();
    }

    private void taiTatCa() {
        taiDoanhThuNgay();
        taiTheoBacSi();
        taiTopDichVu();
    }

    private void taiDoanhThuNgay() {
        try {
            GiaoDien.xoaBang(bangNgay);
            for (Object[] r : dao.doanhThuTheoNgay(txtTu.getText().trim(), txtDen.getText().trim())) {
                GiaoDien.themDong(bangNgay, r[0], r[1], String.format("%,.0f", r[2]),
                        String.format("%,.0f", r[3]), String.format("%,.0f", r[4]));
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void taiTheoBacSi() {
        try {
            GiaoDien.xoaBang(bangBacSi);
            for (Object[] r : dao.doanhThuTheoBacSi(txtTu.getText().trim(), txtDen.getText().trim())) {
                GiaoDien.themDong(bangBacSi, r[0], r[1], r[2], String.format("%,.0f", r[3]));
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void taiTopDichVu() {
        try {
            GiaoDien.xoaBang(bangDichVu);
            for (Object[] r : dao.topDichVu(txtTu.getText().trim(), txtDen.getText().trim())) {
                GiaoDien.themDong(bangDichVu, r[0], r[1], String.format("%,.0f", r[2]));
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }
}
