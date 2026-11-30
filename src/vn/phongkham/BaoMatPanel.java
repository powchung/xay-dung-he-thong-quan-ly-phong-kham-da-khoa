package vn.phongkham;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class BaoMatPanel extends JPanel {

    public BaoMatPanel(NguoiDung nd) {
        setLayout(new BorderLayout(8, 8));
        GiaoDien.nenTrang(this);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel tren = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        GiaoDien.nenTrang(tren);
        tren.add(GiaoDien.tieuDe("Bảo mật cơ sở dữ liệu"));
        JLabel phu = new JLabel("Chương 30, mỗi tab là một kỹ thuật, bấm lần lượt các nút từ trái sang phải");
        phu.setFont(GiaoDien.PHU);
        phu.setForeground(GiaoDien.MUTED);
        tren.add(phu);
        add(tren, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. GRANT / REVOKE + View", new Demo1());
        tabs.addTab("2. Phân quyền theo vai trò", new Demo2());
        tabs.addTab("3. SQL Injection", new Demo3());
        tabs.addTab("4. Bảo mật theo dòng", new Demo4());
        tabs.addTab("5. Audit + Mã hoá", new Demo5());
        add(tabs, BorderLayout.CENTER);
    }

    private static class Demo extends JPanel {

        protected final JTextArea ketQua = new JTextArea();
        protected final JPanel dieuKhien = new JPanel(new GridLayout(0, 2, 8, 6));
        protected final JPanel nhapLieu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        private JScrollPane nutCuon;

        protected interface Viec {
            void chay() throws Exception;
        }

        Demo(String huongDan) {
            setLayout(new BorderLayout(8, 8));
            GiaoDien.nenTrang(this);
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JPanel khoi = new JPanel();
            khoi.setLayout(new BoxLayout(khoi, BoxLayout.Y_AXIS));
            GiaoDien.nenTrang(khoi);
            JTextArea lb = new JTextArea(huongDan.replace("<b>", "").replace("</b>", ""));
            lb.setFont(GiaoDien.PHU);
            lb.setForeground(GiaoDien.MUTED);
            lb.setEditable(false);
            lb.setFocusable(false);
            lb.setLineWrap(true);
            lb.setWrapStyleWord(true);
            lb.setOpaque(false);
            lb.setBorder(BorderFactory.createEmptyBorder());
            lb.setRows(3);
            JPanel huongDanPanel = new JPanel(new BorderLayout());
            GiaoDien.nenTrang(huongDanPanel);
            huongDanPanel.add(lb, BorderLayout.CENTER);
            huongDanPanel.setAlignmentX(LEFT_ALIGNMENT);
            huongDanPanel.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 64));
            khoi.add(huongDanPanel);
            GiaoDien.nenTrang(dieuKhien);
            GiaoDien.nenTrang(nhapLieu);
            nhapLieu.setAlignmentX(LEFT_ALIGNMENT);
            khoi.add(nhapLieu);
            nutCuon = new JScrollPane(dieuKhien,
                    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            nutCuon.setBorder(BorderFactory.createEmptyBorder());
            nutCuon.setAlignmentX(LEFT_ALIGNMENT);
            khoi.add(nutCuon);
            add(khoi, BorderLayout.NORTH);

            ketQua.setEditable(false);
            ketQua.setFont(new Font("Consolas", Font.PLAIN, 13));
            ketQua.setBackground(new Color(0x11, 0x1A, 0x17));
            ketQua.setForeground(new Color(0xEC, 0xE6, 0xD8));
            JScrollPane sp = new JScrollPane(ketQua);
            sp.setBorder(BorderFactory.createLineBorder(new Color(0xD8, 0xCF, 0xBC)));
            add(sp, BorderLayout.CENTER);
        }

        protected final void themNut(String nhan, Viec viec) {
            JButton b = GiaoDien.nut(nhan, "icon-bao-mat.png");
            b.addActionListener(e -> {
                try {
                    viec.chay();
                } catch (Exception ex) {
                    ghi("[LỖI HỆ THỐNG] " + ex);
                }
            });
            JPanel nutBao = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            nutBao.setOpaque(false);
            nutBao.add(b);
            dieuKhien.add(nutBao);
            capNhatChieuCaoNut();
        }

        private void capNhatChieuCaoNut() {
            int chieuCaoNoiDung = dieuKhien.getPreferredSize().height;
            int chieuCaoHienThi = Math.min(chieuCaoNoiDung, 180);
            java.awt.Dimension kichThuoc = new java.awt.Dimension(0, chieuCaoHienThi);
            nutCuon.setPreferredSize(kichThuoc);
            nutCuon.setMinimumSize(kichThuoc);
            nutCuon.setMaximumSize(
                    new java.awt.Dimension(Integer.MAX_VALUE, chieuCaoHienThi));
        }

        protected final void ghi(String s) {
            ketQua.append(s + "\n");
            ketQua.setCaretPosition(ketQua.getDocument().getLength());
        }

        protected final void chayBang(String taiKhoan, String sql) {
            ghi("");
            ghi("--- Tài khoản CSDL: " + taiKhoan);
            ghi("SQL: " + sql);
            try (Connection c = Database.ketNoi(taiKhoan, Database.matKhauDemo());
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                ghi(bang(rs, 15));
            } catch (SQLException e) {
                ghi("[BỊ TỪ CHỐI] " + gon(e));
            }
        }

        protected final void chayBangQuanTri(String sql) {
            ghi("");
            ghi("--- Chạy bằng quyền quản trị (sa)");
            ghi("SQL: " + sql);
            try (Connection c = Database.ketNoi();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                ghi(bang(rs, 15));
            } catch (SQLException e) {
                ghi("[LỖI] " + gon(e));
            }
        }

        protected final void chayQuanTri(String sql) {
            ghi("");
            ghi("--- Chạy bằng quyền quản trị (sa)");
            ghi("SQL: " + sql);
            try (Connection c = Database.ketNoi(); Statement st = c.createStatement()) {
                st.execute(sql);
                ghi("[OK] Đã thực thi.");
            } catch (SQLException e) {
                ghi("[LỖI] " + gon(e));
            }
        }

        protected final void chayCapNhat(String taiKhoan, String sql) {
            ghi("");
            ghi("--- Tài khoản CSDL: " + taiKhoan);
            ghi("SQL: " + sql);
            try (Connection c = Database.ketNoi(taiKhoan, Database.matKhauDemo());
                 Statement st = c.createStatement()) {
                int n = st.executeUpdate(sql);
                ghi("[OK] Đã cập nhật " + n + " dòng - thao tác này đã được ghi vào bảng NhatKy.");
            } catch (SQLException e) {
                ghi("[BỊ TỪ CHỐI] " + gon(e));
            }
        }

        protected final void chayThuTuc(String taiKhoan, String sql) {
            ghi("");
            ghi("--- Tài khoản CSDL: " + taiKhoan);
            ghi("SQL: " + sql);
            try (Connection c = Database.ketNoi(taiKhoan, Database.matKhauDemo());
                 Statement st = c.createStatement()) {
                st.execute(sql);
                ghi("[OK] Thủ tục chạy xong - thao tác đã được ghi vào bảng NhatKy.");
            } catch (SQLException e) {
                ghi("[BỊ TỪ CHỐI] " + gon(e));
            }
        }

        protected final boolean duocPhep(String taiKhoan, String sql) {
            try (Connection c = Database.ketNoi(taiKhoan, Database.matKhauDemo())) {
                c.setAutoCommit(false);
                try (Statement st = c.createStatement()) {
                    st.execute(sql);
                    return true;
                } finally {
                    try {
                        c.rollback();
                    } catch (SQLException boQua) {
                    }
                }
            } catch (SQLException e) {
                return false;
            }
        }

        protected static String bang(ResultSet rs, int toiDaDong) throws SQLException {
            ResultSetMetaData md = rs.getMetaData();
            int soCot = md.getColumnCount();
            int[] rong = new int[soCot + 1];
            StringBuilder sb = new StringBuilder();
            for (int i = 1; i <= soCot; i++) {
                rong[i] = Math.max(8, Math.min(24, md.getColumnLabel(i).length() + 2));
                sb.append(o(md.getColumnLabel(i), rong[i]));
            }
            sb.append('\n');
            int dem = 0;
            while (rs.next() && dem < toiDaDong) {
                for (int i = 1; i <= soCot; i++) {
                    sb.append(o(rs.getString(i), rong[i]));
                }
                sb.append('\n');
                dem++;
            }
            if (dem == 0) {
                sb.append("(không có dòng dữ liệu)\n");
            }
            return sb.toString();
        }

        protected static String o(String v, int rong) {
            String s = (v == null) ? "NULL" : v;
            if (s.length() > rong - 1) {
                s = s.substring(0, rong - 2) + "…";
            }
            StringBuilder sb = new StringBuilder(s);
            while (sb.length() < rong) {
                sb.append(' ');
            }
            return sb.toString();
        }

        protected static String gon(SQLException e) {
            String m = e.getMessage();
            if (m == null) {
                m = e.toString();
            }
            m = m.replace('\r', ' ').replace('\n', ' ');
            if (m.length() > 320) {
                m = m.substring(0, 320) + "...";
            }
            return "Mã lỗi " + e.getErrorCode() + ": " + m;
        }
    }

    private static class Demo1 extends Demo {

        Demo1() {
            super("§30.2 <b>Quyền truy cập tuỳ ý</b> (Discretionary Access Control). "
                + "Tài khoản <b>letan01</b> (lễ tân) không được đọc thẳng bảng BenhNhan. "
                + "Quản trị cấp quyền theo từng CỘT, rồi cho đọc qua VIEW đã che cột nhạy cảm; "
                + "REVOKE là mất quyền ngay lập tức.");
            themNut("Bước 1: Lễ tân đọc thẳng bảng BenhNhan", () -> chayBang("letan01",
                    "SELECT TOP 5 MaBN, HoTen, TienSuBenh FROM dbo.BenhNhan"));
            themNut("Bước 2: Cấp quyền theo CỘT (HoTen, DienThoai)", () -> {
                chayQuanTri("GRANT SELECT ON dbo.BenhNhan (HoTen, DienThoai) TO letan01");
                chayBang("letan01", "SELECT TOP 5 HoTen, DienThoai FROM dbo.BenhNhan");
            });
            themNut("Bước 3: Lễ tân đọc cột tiền sử bệnh (bị DENY)", () -> chayBang("letan01",
                    "SELECT TOP 5 HoTen, TienSuBenh FROM dbo.BenhNhan"));
            themNut("Bước 4: Lễ tân đọc qua VIEW an toàn", () -> chayBang("letan01",
                    "SELECT TOP 5 * FROM dbo.vw_BenhNhan_LeTan"));
            themNut("Bước 5: REVOKE quyền trên view", () -> {
                chayQuanTri("REVOKE SELECT ON dbo.vw_BenhNhan_LeTan FROM role_letan");
                chayBang("letan01", "SELECT TOP 5 * FROM dbo.vw_BenhNhan_LeTan");
            });
            themNut("Cấp lại quyền ban đầu", () -> {
                chayQuanTri("GRANT SELECT ON dbo.vw_BenhNhan_LeTan TO role_letan");
                chayQuanTri("REVOKE SELECT ON dbo.BenhNhan (HoTen, DienThoai) FROM letan01");
            });
            themNut("Xoá màn hình", () -> ketQua.setText(""));
        }
    }

    private static class Demo2 extends Demo {

        private static final String[] TK = { "letan01", "bacsi01", "bacsi02", "ketoan01" };
        private static final String[] MO_TA = {
            "Đọc BenhNhan (HoTen, TienSuBenh)",
            "Xem view vw_BenhNhan_LeTan",
            "Xem view vw_PhieuKham_BacSi",
            "Xem view vw_HoaDon_KeToan",
            "Sửa phiếu khám số 1 (của BS Hùng)",
            "Xem view vw_BenhNhan_CheMat"
        };
        private static final String[] SQL = {
            "SELECT TOP 2 HoTen, TienSuBenh FROM dbo.BenhNhan",
            "SELECT TOP 2 * FROM dbo.vw_BenhNhan_LeTan",
            "SELECT TOP 2 * FROM dbo.vw_PhieuKham_BacSi",
            "SELECT TOP 2 * FROM dbo.vw_HoaDon_KeToan",
            "EXEC dbo.sp_CapNhatPhieuKham 1, N'k', N'k', N'k'",
            "SELECT TOP 2 * FROM dbo.vw_BenhNhan_CheMat"
        };

        Demo2() {
            super("§30.3 <b>Phân quyền theo vai trò</b> (Role-Based Access Control). Bốn tài khoản CSDL thuộc ba vai trò "
                + "role_letan / role_bacsi / role_ketoan. Cùng một bộ sáu câu lệnh, mỗi vai trò nhận kết quả hoặc thông báo "
                + "từ chối khác nhau - quyền không gắn với từng người mà gắn với vai trò.");
            themNut("Xem thành viên các vai trò", () -> chayBangQuanTri(
                    "SELECT r.name AS VaiTro, p.name AS TaiKhoan FROM sys.database_role_members rm "
                  + "JOIN sys.database_principals r ON r.principal_id = rm.role_principal_id "
                  + "JOIN sys.database_principals p ON p.principal_id = rm.member_principal_id "
                  + "ORDER BY r.name, p.name"));
            themNut("Chạy bảng quyền 6 câu lệnh", this::chayBangQuyen);
            themNut("Xoá màn hình", () -> ketQua.setText(""));
        }

        private void chayBangQuyen() {
            ghi("");
            ghi("=== BẢNG QUYỀN: cùng câu lệnh, mỗi vai trò một kết quả ===");
            StringBuilder dau = new StringBuilder(o("Câu lệnh", 40));
            for (String t : TK) {
                dau.append(o(t, 11));
            }
            ghi(dau.toString());
            ghi("--------------------------------------------------------------------------------");
            for (int i = 0; i < SQL.length; i++) {
                StringBuilder dong = new StringBuilder(o(MO_TA[i], 40));
                for (String t : TK) {
                    dong.append(o(duocPhep(t, SQL[i]) ? "ĐƯỢC" : "BỊ CHẶN", 11));
                }
                ghi(dong.toString());
            }
            ghi("");
            ghi("Câu EXEC được chạy trong transaction rồi huỷ (rollback) nên dữ liệu không thay đổi.");
        }
    }

    private static class Demo3 extends Demo {

        private final JTextField txtTen = new JTextField("' OR 1=1--", 26);
        private final JTextField txtMatKhau = new JTextField("123456", 10);

        Demo3() {
            super("§30.4 <b>SQL Injection</b>. Ô nhập bên dưới được đưa thẳng vào câu lệnh ở chế độ "
                + "“nối chuỗi” (có lỗ hổng) và vào tham số ở chế độ “tham số hoá” (an toàn). "
                + "Cả hai đều chạy trên đúng một câu lệnh đăng nhập của hệ thống.");
            nhapLieu.add(new JLabel("Tên đăng nhập:"));
            nhapLieu.add(txtTen);
            nhapLieu.add(new JLabel("Mật khẩu:"));
            nhapLieu.add(txtMatKhau);
            themNut("Đăng nhập KIỂU NỐI CHUỖI (lỗ hổng)", this::dangNhapNoiChuoi);
            themNut("Đăng nhập KIỂU THAM SỐ HOÁ (an toàn)", this::dangNhapAnToan);
            themNut("Tấn công UNION: moi bảng băm mật khẩu", this::tanCongUnion);
            themNut("Xoá màn hình", () -> ketQua.setText(""));
        }

        private void dangNhapNoiChuoi() throws Exception {
            String ten = txtTen.getText();
            String sql = "SELECT MaNV, HoTen, TenDangNhap FROM dbo.NhanVien "
                       + "WHERE TenDangNhap='" + ten + "' AND MatKhauHash='" + MatKhau.bam(txtMatKhau.getText()) + "'";
            ghi("");
            ghi("=== KIỂU NỐI CHUỖI (có lỗ hổng) ===");
            ghi("Người dùng nhập: " + ten);
            ghi("Câu lệnh THỰC SỰ gửi xuống SQL Server:");
            ghi("   " + sql);
            try (Connection c = Database.ketNoi();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                List<String> dong = new ArrayList<String>();
                while (rs.next()) {
                    dong.add(rs.getString("MaNV") + " | " + rs.getString("HoTen") + " | " + rs.getString("TenDangNhap"));
                }
                if (dong.isEmpty()) {
                    ghi(">>> Không đăng nhập được.");
                } else {
                    ghi(">>> ĐĂNG NHẬP THÀNH CÔNG - trả về " + dong.size() + " dòng:");
                    for (String s : dong) {
                        ghi("    " + s);
                    }
                }
            } catch (SQLException e) {
                ghi("[LỖI] " + gon(e));
            }
        }

        private void dangNhapAnToan() throws Exception {
            String sql = "SELECT MaNV, HoTen, TenDangNhap FROM dbo.NhanVien WHERE TenDangNhap = ? AND MatKhauHash = ?";
            ghi("");
            ghi("=== KIỂU THAM SỐ HOÁ (an toàn) ===");
            ghi("Câu lệnh gửi xuống SQL Server (dấu ? là tham số, không phải chuỗi ghép):");
            ghi("   " + sql);
            try (Connection c = Database.ketNoi();
                 PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, txtTen.getText());
                ps.setString(2, MatKhau.bam(txtMatKhau.getText()));
                try (ResultSet rs = ps.executeQuery()) {
                    int dem = 0;
                    while (rs.next()) {
                        dem++;
                    }
                    if (dem == 0) {
                        ghi(">>> Không đăng nhập được. Toàn bộ chuỗi nhập vào bị coi là DỮ LIỆU, không phải câu lệnh.");
                    } else {
                        ghi(">>> Đăng nhập thành công (" + dem + " dòng).");
                    }
                }
            }
        }

        private void tanCongUnion() throws Exception {
            txtTen.setText("x' UNION SELECT MaNV, TenDangNhap, MatKhauHash FROM dbo.NhanVien--");
            txtMatKhau.setText("bat ky");
            ghi("");
            ghi("=== TẤN CÔNG UNION-BASED ===");
            dangNhapNoiChuoi();
            ghi("=> Chỉ bằng một dấu nháy, kẻ tấn công lấy được tên đăng nhập và MÃ BĂM mật khẩu của toàn bộ nhân viên.");
        }
    }

    private static class Demo4 extends Demo {

        Demo4() {
            super("§30.3 <b>Bảo mật theo dòng</b>. Khi ĐỌC, view vw_PhieuKham_BacSi lọc theo <b>USER_NAME()</b>. "
                + "Khi GHI, thủ tục sp_CapNhatPhieuKham kiểm tra chủ phiếu. Bác sĩ không có quyền chạm thẳng vào bảng gốc.");
            themNut("bacsi01 đọc bảng gốc (bị chặn)", () -> chayBang("bacsi01",
                    "SELECT TOP 5 * FROM dbo.PhieuKham"));
            themNut("bacsi01 xem phiếu của mình", () -> chayBang("bacsi01",
                    "SELECT MaPhieuKham, TenBenhNhan, TenBacSi, ChanDoan FROM dbo.vw_PhieuKham_BacSi ORDER BY MaPhieuKham"));
            themNut("bacsi02 xem phiếu của mình", () -> chayBang("bacsi02",
                    "SELECT MaPhieuKham, TenBenhNhan, TenBacSi, ChanDoan FROM dbo.vw_PhieuKham_BacSi ORDER BY MaPhieuKham"));
            themNut("bacsi02 đọc thẳng LichHen (bị chặn)", () -> chayBang("bacsi02",
                    "SELECT TOP 5 * FROM dbo.LichHen"));
            themNut("bacsi01 sửa phiếu của mình (có audit)", () -> chayThuTuc("bacsi01",
                    "EXEC dbo.sp_CapNhatPhieuKham 1, N'Đau thượng vị, ợ nóng', N'Viêm dạ dày trào ngược', "
                  + "N'Đã kiểm tra lại - bác sĩ Hùng'"));
            themNut("bacsi02 sửa phiếu của BS Hùng (bị chặn)", () -> chayThuTuc("bacsi02",
                    "EXEC dbo.sp_CapNhatPhieuKham 1, N'x', N'x', N'x'"));
            themNut("bacsi02 đọc thẳng ChiTietDichVu (bị chặn)", () -> chayBang("bacsi02",
                    "SELECT TOP 5 * FROM dbo.ChiTietDichVu"));
            themNut("bacsi02 thêm dịch vụ vào phiếu BS Hùng (bị chặn)", () -> chayThuTuc("bacsi02",
                    "EXEC dbo.sp_ThemDichVuPhieu 1, 1, 1"));
            themNut("bacsi01 đọc tiền sử mọi bệnh nhân (bị chặn)", () -> chayBang("bacsi01",
                    "SELECT TOP 5 MaBN, HoTen, TienSuBenh FROM dbo.BenhNhan"));
            themNut("Lễ tân thử đọc view của bác sĩ", () -> chayBang("letan01",
                    "SELECT * FROM dbo.vw_PhieuKham_BacSi"));
            themNut("Xoá màn hình", () -> ketQua.setText(""));
        }
    }

    private static class Demo5 extends Demo {

        Demo5() {
            super("§30.1.4 + §30.7 <b>Nhật ký kiểm toán</b> và <b>mã hoá</b>. Trigger ghi mọi thao tác trên BenhNhan / "
                + "PhieuKham / HoaDon vào bảng NhatKy kèm tài khoản CSDL đã thực hiện. Số CCCD được mã hoá bằng chứng chỉ; "
                + "mật khẩu lưu dạng băm SHA-256 có salt. Bấm từ 1 đến 9 theo thứ tự.");
            themNut("1. Mã hoá số CCCD", () -> chayQuanTri(
                    "UPDATE dbo.BenhNhan SET SoCCCD_MaHoa = ENCRYPTBYCERT(CERT_ID(N'CertPhongKham'), SoCCCD) "
                  + "WHERE SoCCCD IS NOT NULL AND SoCCCD_MaHoa IS NULL"));
            themNut("2. Xem bảng: bản rõ và bản mã", () -> chayBangQuanTri(
                    "SELECT TOP 5 MaBN, HoTen, SoCCCD, SoCCCD_MaHoa FROM dbo.BenhNhan"));
            themNut("3. Xoá cột gốc (chỉ giữ bản mã)", () -> chayQuanTri(
                    "UPDATE dbo.BenhNhan SET SoCCCD = NULL WHERE SoCCCD_MaHoa IS NOT NULL"));
            themNut("4. Đọc bảng sau khi xoá cột gốc", () -> chayBangQuanTri(
                    "SELECT TOP 5 MaBN, HoTen, SoCCCD, SoCCCD_MaHoa FROM dbo.BenhNhan"));
            themNut("5. Kế toán giải mã qua view", () -> chayBang("ketoan01",
                    "SELECT TOP 5 MaBN, HoTen, SoCCCD_GiaiMa FROM dbo.vw_BenhNhan_CheMat"));
            themNut("6. Lễ tân thử giải mã (bị chặn)", () -> chayBang("letan01",
                    "SELECT TOP 5 MaBN, HoTen, SoCCCD_GiaiMa FROM dbo.vw_BenhNhan_CheMat"));
            themNut("7. Khôi phục cột gốc", () -> chayQuanTri(
                    "UPDATE dbo.BenhNhan SET SoCCCD = CONVERT(VARCHAR(12), DECRYPTBYCERT(CERT_ID(N'CertPhongKham'), SoCCCD_MaHoa)) "
                  + "WHERE SoCCCD_MaHoa IS NOT NULL"));
            themNut("8. Mật khẩu '123456' khi có salt", () -> chayBangQuanTri(
                    "SELECT TOP 6 TenDangNhap, LEFT(MatKhauSalt, 16) AS Salt, LEFT(MatKhauHash, 24) AS MaBam FROM dbo.NhanVien"));
            themNut("9. Nhật ký kiểm toán NhatKy", () -> chayBangQuanTri(
                    "SELECT TOP 12 ThoiGian, TenDangNhap, HanhDong, BangTacDong, NoiDung FROM dbo.NhatKy ORDER BY MaLog DESC"));
            themNut("Xoá màn hình", () -> ketQua.setText(""));
        }
    }
}
