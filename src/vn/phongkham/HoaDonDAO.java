package vn.phongkham;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    public List<PhieuKham> chuaThanhToan() throws Exception {
        List<PhieuKham> ds = new ArrayList<PhieuKham>();
        String sql = "SELECT MaPhieuKham, MaBN, CONVERT(VARCHAR(16), NgayKham, 103) AS NgayKhamHT, "
                   + "TenBenhNhan, TenBacSi, SoDichVu FROM dbo.vw_PhieuChuaThanhToan "
                   + "ORDER BY NgayKham DESC";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PhieuKham p = new PhieuKham();
                p.maPhieuKham = rs.getInt("MaPhieuKham");
                p.maBN = rs.getInt("MaBN");
                p.ngayKham = rs.getString("NgayKhamHT");
                p.tenBenhNhan = rs.getString("TenBenhNhan");
                p.tenBacSi = rs.getString("TenBacSi");
                p.soDichVu = rs.getInt("SoDichVu");
                ds.add(p);
            }
        }
        return ds;
    }

    public double[] tamTinh(int maPhieuKham) throws Exception {
        double tienDV = 0;
        double tienThuoc = 0;
        double mucHuong = 0;
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(
                "SELECT TienDichVu, TienThuoc, MucHuong FROM dbo.vw_TamTinhHoaDon WHERE MaPhieuKham = ?")) {
            ps.setInt(1, maPhieuKham);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tienDV = rs.getDouble("TienDichVu");
                    tienThuoc = rs.getDouble("TienThuoc");
                    mucHuong = rs.getDouble("MucHuong");
                }
            }
        }
        double tong = tienDV + tienThuoc;
        double bhyt = Math.floor(tong * mucHuong / 100.0);
        return new double[] { tienDV, tienThuoc, tong, mucHuong, bhyt, tong - bhyt };
    }

    public String cccdGiaiMa(int maBN) throws Exception {
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(
                "SELECT SoCCCD_GiaiMa FROM dbo.vw_BenhNhan_CheMat WHERE MaBN = ?")) {
            ps.setInt(1, maBN);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String s = rs.getString(1);
                    return s == null ? "(không có)" : s;
                }
            }
        }
        return "(không có)";
    }

    public void lapHoaDon(int maPhieuKham, int maNV) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_TaoHoaDon(?, ?)}")) {
            cs.setInt(1, maPhieuKham);
            cs.setInt(2, maNV);
            cs.execute();
        }
    }

    public List<HoaDon> daLap() throws Exception {
        List<HoaDon> ds = new ArrayList<HoaDon>();
        String sql = "SELECT MaHoaDon, CONVERT(VARCHAR(16), NgayLap, 103) AS NgayLapHT, TenBenhNhan, NhanVienLap, "
                   + "TongTien, BHYTTra, BenhNhanTra, HinhThucTT FROM dbo.vw_HoaDonDayDu "
                   + "ORDER BY NgayLap DESC, MaHoaDon DESC";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HoaDon h = new HoaDon();
                h.maHoaDon = rs.getInt("MaHoaDon");
                h.ngayLap = rs.getString("NgayLapHT");
                h.tenBenhNhan = rs.getString("TenBenhNhan");
                h.tenNhanVien = rs.getString("NhanVienLap");
                h.tongTien = rs.getDouble("TongTien");
                h.bhytTra = rs.getDouble("BHYTTra");
                h.benhNhanTra = rs.getDouble("BenhNhanTra");
                h.hinhThucTT = rs.getString("HinhThucTT");
                ds.add(h);
            }
        }
        return ds;
    }
}