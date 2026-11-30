package vn.phongkham;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.CallableStatement;

public class LichHenDAO {

    private static final String GOC =
        "SELECT MaLichHen, NgayHen, CONVERT(VARCHAR(5), GioHen, 108) AS GioHen, LyDo, TrangThai, "
      + "MaBN, TenBenhNhan, MaNV, TenBacSi FROM dbo.vw_LichHen ";

    public List<LichHen> theoTrangThai(String trangThai) throws Exception {
        List<LichHen> ds = new ArrayList<LichHen>();
        boolean loc = trangThai != null && !trangThai.isEmpty();
        String sql = GOC + (loc ? "WHERE TrangThai = ? " : "");
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (loc) {
                ps.setString(1, trangThai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LichHen l = new LichHen();
                    l.maLichHen = rs.getInt("MaLichHen");
                    l.maBN = rs.getInt("MaBN");
                    l.maNV = rs.getInt("MaNV");
                    l.ngayHen = rs.getDate("NgayHen").toString();
                    l.gioHen = rs.getString("GioHen");
                    l.tenBenhNhan = rs.getString("TenBenhNhan");
                    l.tenBacSi = rs.getString("TenBacSi");
                    l.lyDo = rs.getString("LyDo");
                    l.trangThai = rs.getString("TrangThai");
                    ds.add(l);
                }
            }
        }
        return ds;
    }

    public void datLich(int maBN, int maNV, String ngayHen, String gioHen, String lyDo) throws Exception {
        String sql = "INSERT INTO dbo.LichHen (MaBN, MaNV, NgayHen, GioHen, LyDo, TrangThai) "
                   + "VALUES (?, ?, ?, ?, ?, N'Chờ khám')";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maBN);
            ps.setInt(2, maNV);
            ps.setDate(3, java.sql.Date.valueOf(ngayHen.trim()));
            ps.setString(4, gioHen.trim());
            ps.setString(5, lyDo);
            ps.executeUpdate();
        }
    }

    public void doiTrangThai(int maLichHen, String trangThai) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_DoiTrangThaiLichHen(?, ?)}")) {
            cs.setInt(1, maLichHen);
            cs.setString(2, trangThai);
            cs.execute();
        }
    }

    public List<LichHen> choKham() throws Exception {
        return theoTrangThai("Chờ khám");
    }
}