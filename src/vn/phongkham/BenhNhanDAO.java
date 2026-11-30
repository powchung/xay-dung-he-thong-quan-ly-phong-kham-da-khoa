package vn.phongkham;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BenhNhanDAO {

    private static final String COT =
        "MaBN, HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi, SoCCCD, SoBHYT, MucHuong, TienSuBenh, DiUng, TrangThai";

    public List<BenhNhan> timKiem(String tuKhoa) throws Exception {
        String tk = tuKhoa == null ? "" : tuKhoa.trim();
        return Database.laQuanTri() ? timKiemDayDu(tk) : timKiemDaChe(tk);
    }

    private List<BenhNhan> timKiemDayDu(String tk) throws Exception {
        List<BenhNhan> ds = new ArrayList<BenhNhan>();
        String sql = "SELECT " + COT + " FROM dbo.BenhNhan "
                   + "WHERE ? = N'' OR HoTen LIKE ? OR DienThoai LIKE ? OR SoCCCD LIKE ? ORDER BY HoTen";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tk);
            ps.setString(2, "%" + tk + "%");
            ps.setString(3, "%" + tk + "%");
            ps.setString(4, "%" + tk + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BenhNhan b = docChung(rs);
                    b.soCCCD = rs.getString("SoCCCD");
                    b.tienSuBenh = rs.getString("TienSuBenh");
                    b.diUng = rs.getString("DiUng");
                    ds.add(b);
                }
            }
        }
        return ds;
    }

    private List<BenhNhan> timKiemDaChe(String tk) throws Exception {
        List<BenhNhan> ds = new ArrayList<BenhNhan>();
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_TimBenhNhan_LeTan(?)}")) {
            cs.setString(1, tk);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    BenhNhan b = docChung(rs);
                    String cuoi = rs.getString("BonSoCuoiCCCD");
                    b.soCCCD = cuoi == null ? "" : "********" + cuoi;
                    b.tienSuBenh = "";
                    b.diUng = "";
                    ds.add(b);
                }
            }
        }
        return ds;
    }

    private BenhNhan docChung(ResultSet rs) throws SQLException {
        BenhNhan b = new BenhNhan();
        b.maBN = rs.getInt("MaBN");
        b.hoTen = rs.getString("HoTen");
        java.sql.Date ns = rs.getDate("NgaySinh");
        b.ngaySinh = ns == null ? "" : ns.toString();
        b.gioiTinh = rs.getString("GioiTinh");
        b.dienThoai = rs.getString("DienThoai");
        b.diaChi = rs.getString("DiaChi");
        b.soBHYT = rs.getString("SoBHYT");
        b.mucHuong = rs.getDouble("MucHuong");
        b.trangThai = rs.getString("TrangThai");
        return b;
    }

    private static void datNgay(PreparedStatement ps, int vitri, String ngay) throws SQLException {
        if (ngay == null || ngay.trim().isEmpty()) {
            ps.setNull(vitri, Types.DATE);
        } else {
            ps.setDate(vitri, java.sql.Date.valueOf(ngay.trim()));
        }
    }

    private static String rongThanhNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }

    public int them(BenhNhan b) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_ThemBenhNhan(?,?,?,?,?,?,?,?,?)}")) {
            cs.setString(1, b.hoTen);
            datNgay(cs, 2, b.ngaySinh);
            cs.setString(3, b.gioiTinh);
            cs.setString(4, b.dienThoai);
            cs.setString(5, b.diaChi);
            cs.setString(6, rongThanhNull(b.soCCCD));
            cs.setString(7, b.soBHYT);
            cs.setDouble(8, b.mucHuong);
            cs.registerOutParameter(9, Types.INTEGER);
            cs.execute();
            return cs.getInt(9);
        }
    }

    public void sua(BenhNhan b) throws Exception {
        Connection c = Database.ketNoi();
        try {
            c.setAutoCommit(false);
            try (CallableStatement cs = c.prepareCall("{call dbo.sp_CapNhatBenhNhan_LeTan(?,?,?,?,?,?,?,?,?)}")) {
                cs.setInt(1, b.maBN);
                cs.setString(2, b.hoTen);
                datNgay(cs, 3, b.ngaySinh);
                cs.setString(4, b.gioiTinh);
                cs.setString(5, b.dienThoai);
                cs.setString(6, b.diaChi);
                cs.setString(7, rongThanhNull(b.soCCCD));
                cs.setString(8, b.soBHYT);
                cs.setDouble(9, b.mucHuong);
                cs.execute();
            }
            if (Database.laQuanTri()) {
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE dbo.BenhNhan SET TienSuBenh = ?, DiUng = ? WHERE MaBN = ?")) {
                    ps.setString(1, b.tienSuBenh);
                    ps.setString(2, b.diUng);
                    ps.setInt(3, b.maBN);
                    ps.executeUpdate();
                }
            }
            c.commit();
        } catch (Exception e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
            c.close();
        }
    }

    public void ngungHoatDong(int maBN) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_NgungBenhNhan(?)}")) {
            cs.setInt(1, maBN);
            cs.execute();
        }
    }
}
