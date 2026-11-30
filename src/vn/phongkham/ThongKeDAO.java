package vn.phongkham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ThongKeDAO {

    public Object[][] doanhThuTheoNgay(String tuNgay, String denNgay) throws Exception {
        List<Object[]> ds = new ArrayList<Object[]>();
        String sql = "SELECT Ngay, SoHoaDon, DoanhThu, BaoHiemTra, BenhNhanTra FROM dbo.vw_DoanhThuTheoNgay "
                   + "WHERE Ngay BETWEEN ? AND ? ORDER BY Ngay";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tuNgay));
            ps.setDate(2, java.sql.Date.valueOf(denNgay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[] { rs.getDate("Ngay").toString(), rs.getInt("SoHoaDon"),
                            rs.getDouble("DoanhThu"), rs.getDouble("BaoHiemTra"), rs.getDouble("BenhNhanTra") });
                }
            }
        }
        return ds.toArray(new Object[0][]);
    }

    public Object[][] doanhThuTheoBacSi(String tuNgay, String denNgay) throws Exception {
        List<Object[]> ds = new ArrayList<Object[]>();
        String sql = "SELECT BacSi, ChuyenKhoa, SUM(SoPhieu) AS SoPhieu, SUM(DoanhThu) AS DoanhThu "
                   + "FROM dbo.vw_DoanhThuBacSi WHERE NgayLap BETWEEN ? AND ? "
                   + "GROUP BY MaNV, BacSi, ChuyenKhoa ORDER BY SUM(DoanhThu) DESC";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tuNgay));
            ps.setDate(2, java.sql.Date.valueOf(denNgay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[] { rs.getString("BacSi"), rs.getString("ChuyenKhoa"),
                            rs.getInt("SoPhieu"), rs.getDouble("DoanhThu") });
                }
            }
        }
        return ds.toArray(new Object[0][]);
    }

    public Object[][] topDichVu(String tuNgay, String denNgay) throws Exception {
        List<Object[]> ds = new ArrayList<Object[]>();
        String sql = "SELECT TOP 10 MaDichVu, TenDichVu, SUM(SoLan) AS SoLan, SUM(DoanhThu) AS DoanhThu "
                   + "FROM dbo.vw_DichVuChiDinhTheoNgay WHERE Ngay BETWEEN ? AND ? "
                   + "GROUP BY MaDichVu, TenDichVu ORDER BY SUM(SoLan) DESC, TenDichVu";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tuNgay));
            ps.setDate(2, java.sql.Date.valueOf(denNgay));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[] { rs.getString("TenDichVu"), rs.getInt("SoLan"),
                            rs.getDouble("DoanhThu") });
                }
            }
        }
        return ds.toArray(new Object[0][]);
    }
}
