package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.RowSorter;
import javax.swing.JTable;
import javax.swing.SortOrder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.JTextField;

public class LichHenPanel extends JPanel {

    private final LichHenDAO dao = new LichHenDAO();
    private final List<LichHen> ds = new ArrayList<LichHen>();
    private final JComboBox<String> cbLoc = new JComboBox<String>(
            new String[] { "Tất cả", "Chờ khám", "Đã khám", "Đã hủy", "Không đến" });
    private final JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final JTable bang = GiaoDien.taoBang("Mã", "Ngày hẹn", "Giờ", "Bệnh nhân", "Lý do", "Bác sĩ", "Trạng thái");

    public LichHenPanel(NguoiDung nd) {
        setLayout(new BorderLayout(10, 10));
        GiaoDien.nenTrang(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        LichHenRowSorter sapXep = new LichHenRowSorter(bang.getModel());
        bang.setRowSorter(sapXep);
        sapXep.setMaxSortKeys(1);
        for (int cot = 0; cot < bang.getColumnCount(); cot++) {
            sapXep.setSortable(cot, cot == 1);
        }
        sapXep.setComparator(0, (ma1, ma2) ->
                Integer.compare(Integer.parseInt(ma1.toString()), Integer.parseInt(ma2.toString())));
        sapXep.setComparator(1, (ngay1, ngay2) ->
                ((LocalDateTime) ngay1).compareTo((LocalDateTime) ngay2));
        sapXep.setComparator(2, (gio1, gio2) ->
                LocalTime.parse(gio1.toString()).compareTo(LocalTime.parse(gio2.toString())));
        bang.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void setValue(Object value) {
                setText(value instanceof LocalDateTime
                        ? ((LocalDateTime) value).toLocalDate().toString()
                        : "");
            }
        });

        GiaoDien.nenTrang(tren);
        tren.add(GiaoDien.tieuDe("Lịch hẹn"));
        tren.add(new JLabel("   Trạng thái:"));
        tren.add(cbLoc);
        JButton btnLoc = GiaoDien.nut("Lọc", "icon-tim-kiem.png");
        btnLoc.addActionListener(e -> taiDuLieu());
        tren.add(btnLoc);
        if (nd.laLeTan() || nd.laQuanTri()) {
            JButton btnDat = GiaoDien.nut("Đặt lịch mới", "icon-lich-hen.png");
            btnDat.addActionListener(e -> datLich());
            tren.add(btnDat);
        }
        JButton btnDaKham = GiaoDien.nut("Đánh dấu đã khám", "icon-xac-nhan.png");
        btnDaKham.addActionListener(e -> doiTrangThai("Đã khám"));
        tren.add(btnDaKham);
        JButton btnKhongDen = GiaoDien.nut("Không đến", "icon-khong-den.png");
        btnKhongDen.addActionListener(e -> doiTrangThai("Không đến"));
        tren.add(btnKhongDen);
        JButton btnHuy = GiaoDien.nut("Huỷ lịch", "icon-huy.png");
        btnHuy.addActionListener(e -> doiTrangThai("Đã hủy"));
        tren.add(btnHuy);
        add(tren, BorderLayout.NORTH);

        add(GiaoDien.cuon(bang), BorderLayout.CENTER);

        taiDuLieu();
    }

    private static final class LichHenRowSorter extends TableRowSorter<TableModel> {
        private LichHenRowSorter(TableModel model) {
            super(model);
        }

        @Override
        public void toggleSortOrder(int column) {
            if (column != 1) {
                return;
            }
            List<? extends RowSorter.SortKey> sortKeys = getSortKeys();
            if (sortKeys.isEmpty()) {
                setSortKeys(Collections.singletonList(
                        new RowSorter.SortKey(column, SortOrder.ASCENDING)));
            } else if (sortKeys.get(0).getSortOrder() == SortOrder.ASCENDING) {
                setSortKeys(Collections.singletonList(
                        new RowSorter.SortKey(column, SortOrder.DESCENDING)));
            } else {
                setSortKeys(Collections.singletonList(
                        new RowSorter.SortKey(column, SortOrder.ASCENDING)));
            }
        }
    }

    private void taiDuLieu() {
        String loc = (String) cbLoc.getSelectedItem();
        try {
            ds.clear();
            ds.addAll(dao.theoTrangThai("Tất cả".equals(loc) ? "" : loc));
            GiaoDien.xoaBang(bang);
            for (LichHen l : ds) {
                LocalDateTime ngayGio = LocalDate.parse(l.ngayHen)
                        .atTime(LocalTime.parse(l.gioHen));
                GiaoDien.themDong(bang, l.maLichHen, ngayGio, l.gioHen,
                        l.tenBenhNhan, l.lyDo, l.tenBacSi, l.trangThai);
            }
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void datLich() {
        JTextField txtBN = new JTextField();
        JTextField txtBS = new JTextField("1");
        JTextField txtNgay = new JTextField("2026-01-20");
        JTextField txtGio = new JTextField("08:30");
        JTextField txtLyDo = new JTextField();

        JPanel f = new JPanel(new GridLayout(0, 2, 8, 8));
        f.add(new JLabel("Mã bệnh nhân"));
        f.add(txtBN);
        f.add(new JLabel("Mã bác sĩ (1-6)"));
        f.add(txtBS);
        f.add(new JLabel("Ngày hẹn (yyyy-MM-dd)"));
        f.add(txtNgay);
        f.add(new JLabel("Giờ hẹn (hh:mm)"));
        f.add(txtGio);
        f.add(new JLabel("Lý do khám"));
        f.add(txtLyDo);

        int chon = JOptionPane.showConfirmDialog(this, f, "Đặt lịch hẹn", JOptionPane.OK_CANCEL_OPTION);
        if (chon != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int maBN = Integer.parseInt(txtBN.getText().trim());
            int maBS = Integer.parseInt(txtBS.getText().trim());
            dao.datLich(maBN, maBS, txtNgay.getText(), txtGio.getText(), txtLyDo.getText());
            GiaoDien.thongBao(this, "Đã đặt lịch hẹn.");
            taiDuLieu();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }

    private void doiTrangThai(String trangThai) {
        int dong = bang.getSelectedRow();
        if (dong < 0) {
            GiaoDien.thongBao(this, "Chọn một lịch hẹn trong bảng trước.");
            return;
        }
        int dongModel = bang.convertRowIndexToModel(dong);
        if (dongModel < 0 || dongModel >= ds.size()) {
            GiaoDien.thongBao(this, "Không xác định được lịch hẹn đã chọn.");
            return;
        }
        try {
            dao.doiTrangThai(ds.get(dongModel).maLichHen, trangThai);
            GiaoDien.thongBao(this, "Đã chuyển trạng thái sang: " + trangThai);
            taiDuLieu();
        } catch (Exception ex) {
            GiaoDien.loi(this, ex);
        }
    }
}