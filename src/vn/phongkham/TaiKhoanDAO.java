package vn.phongkham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TaiKhoanDAO {

    public NguoiDung dangNhap(String tenDangNhap, String matKhau) throws Exception {
        Database.dangXuat();
        String sql = "SELECT nv.MaNV, nv.HoTen, nv.TenDangNhap, nv.MaVaiTro, vt.TenVaiTro, "
                   + "nv.MatKhauSalt, nv.MatKhauHash "
                   + "FROM dbo.NhanVien nv JOIN dbo.VaiTro vt ON vt.MaVaiTro = nv.MaVaiTro "
                   + "WHERE nv.TenDangNhap = ? AND nv.TrangThai <> N'Đã nghỉ'";
        try (Connection c = Database.ketNoiQuanTri(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String salt = rs.getString("MatKhauSalt");
                    String hashLuu = rs.getString("MatKhauHash");
                    String hashNhap = (salt == null || salt.isEmpty())
                            ? MatKhau.bam(matKhau)
                            : MatKhau.bamCoSalt(salt, matKhau);
                    if (hashLuu != null && hashLuu.equalsIgnoreCase(hashNhap)) {
                        NguoiDung nd = new NguoiDung(rs.getInt("MaNV"), rs.getString("HoTen"),
                                rs.getString("TenDangNhap"), rs.getInt("MaVaiTro"), rs.getString("TenVaiTro"));
                        chonTaiKhoanCSDL(c, nd);
                        return nd;
                    }
                }
            }
        }
        return null;
    }

    private void chonTaiKhoanCSDL(Connection quanTri, NguoiDung nd) {
        if (nd.laQuanTri()) {
            Database.dangXuat();
            return;
        }
        String tk = null;
        try (PreparedStatement ps = quanTri.prepareStatement(
                "SELECT TenDangNhap FROM dbo.NguoiDungCSDL WHERE MaNV = ?")) {
            ps.setInt(1, nd.maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tk = rs.getString(1);
                }
            }
        } catch (SQLException e) {
        }
        if (tk == null && nd.laLeTan()) {
            tk = "letan01";
        } else if (tk == null && nd.laKeToan()) {
            tk = "ketoan01";
        }
        if (tk == null) {
            throw new IllegalStateException("Nhân viên này chưa có tài khoản SQL Server tương ứng. "
                    + "Hãy chạy 04_security.sql (bản mới nhất).");
        }
        String mk = Database.matKhauDemo();
        try (Connection thu = Database.ketNoi(tk, mk)) {
            thu.getCatalog();
        } catch (SQLException e) {
            throw new IllegalStateException("Không đăng nhập được SQL Server bằng tài khoản " + tk
                    + ". Đã chạy 04_security.sql chưa, và demo.password có khớp mật khẩu trong file đó không?");
        }
        Database.datPhien(tk, mk);
    }
}
