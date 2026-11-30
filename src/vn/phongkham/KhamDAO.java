package vn.phongkham;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.Types;

public class KhamDAO {

    public List<PhieuKham> danhSach() throws Exception {
        List<PhieuKham> ds = new ArrayList<PhieuKham>();
        String sql = "SELECT MaPhieuKham, MaBN, CONVERT(VARCHAR(16), NgayKham, 103) AS NgayKhamHT, "
                   + "TenBenhNhan, TenBacSi, TienSuBenh, DiUng, TrieuChung, ChanDoan, KetLuan "
                   + "FROM dbo.vw_PhieuKham_BacSi ORDER BY NgayKham DESC";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PhieuKham p = new PhieuKham();
                p.maPhieuKham = rs.getInt("MaPhieuKham");
                p.maBN = rs.getInt("MaBN");
                p.ngayKham = rs.getString("NgayKhamHT");
                p.tenBenhNhan = rs.getString("TenBenhNhan");
                p.tenBacSi = rs.getString("TenBacSi");
                p.tienSuBenh = rs.getString("TienSuBenh");
                p.diUng = rs.getString("DiUng");
                p.trieuChung = rs.getString("TrieuChung");
                p.chanDoan = rs.getString("ChanDoan");
                p.ketLuan = rs.getString("KetLuan");
                ds.add(p);
            }
        }
        return ds;
    }

    public List<BenhNhan> danhSachBenhNhan() throws Exception {
        List<BenhNhan> ds = new ArrayList<BenhNhan>();
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(
                "SELECT MaBN, HoTen FROM dbo.BenhNhan ORDER BY HoTen");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BenhNhan b = new BenhNhan();
                b.maBN = rs.getInt("MaBN");
                b.hoTen = rs.getString("HoTen");
                ds.add(b);
            }
        }
        return ds;
    }

    public int taoPhieuTuLichHen(int maLichHen) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_TaoPhieuKham(?, ?, ?)}")) {
            cs.setInt(1, maLichHen);
            cs.setNull(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            return cs.getInt(3);
        }
    }

    public int taoPhieuVangLai(int maBN) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_TaoPhieuKham(?, ?, ?)}")) {
            cs.setNull(1, Types.INTEGER);
            cs.setInt(2, maBN);
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            return cs.getInt(3);
        }
    }

    public void capNhatChanDoan(int maPhieuKham, String trieuChung, String chanDoan, String ketLuan) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_CapNhatPhieuKham(?, ?, ?, ?)}")) {
            cs.setInt(1, maPhieuKham);
            cs.setString(2, trieuChung);
            cs.setString(3, chanDoan);
            cs.setString(4, ketLuan);
            cs.execute();
        }
    }

    public Object[][] chiTietDichVu(int maPhieuKham) throws Exception {
        List<Object[]> ds = new ArrayList<Object[]>();
        String sql = "SELECT MaDichVu, TenDichVu, SoLuong, DonGia, ThanhTien "
                   + "FROM dbo.vw_ChiTietDichVu_BacSi WHERE MaPhieuKham = ? ORDER BY TenDichVu";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPhieuKham);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[] { rs.getInt("MaDichVu"), rs.getString("TenDichVu"),
                            rs.getInt("SoLuong"), rs.getDouble("DonGia"), rs.getDouble("ThanhTien") });
                }
            }
        }
        return ds.toArray(new Object[0][]);
    }

    public Object[][] donThuoc(int maPhieuKham) throws Exception {
        List<Object[]> ds = new ArrayList<Object[]>();
        String sql = "SELECT MaThuoc, TenThuoc, SoLuong, DonViTinh, DonGia, ThanhTien, LieuDung "
                   + "FROM dbo.vw_DonThuoc_BacSi WHERE MaPhieuKham = ? ORDER BY TenThuoc";
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, maPhieuKham);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[] { rs.getInt("MaThuoc"), rs.getString("TenThuoc"), rs.getInt("SoLuong"),
                            rs.getString("DonViTinh"), rs.getDouble("DonGia"),
                            rs.getDouble("ThanhTien"), rs.getString("LieuDung") });
                }
            }
        }
        return ds.toArray(new Object[0][]);
    }

    public void themDichVu(int maPhieuKham, int maDichVu, int soLuong) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_ThemDichVuPhieu(?, ?, ?)}")) {
            cs.setInt(1, maPhieuKham);
            cs.setInt(2, maDichVu);
            cs.setInt(3, soLuong);
            cs.execute();
        }
    }

    public void xoaDichVu(int maPhieuKham, int maDichVu) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_XoaDichVuPhieu(?, ?)}")) {
            cs.setInt(1, maPhieuKham);
            cs.setInt(2, maDichVu);
            cs.execute();
        }
    }

    public void keThuoc(int maPhieuKham, int maThuoc, int soLuong, String lieuDung) throws Exception {
        try (Connection c = Database.ketNoi();
             CallableStatement cs = c.prepareCall("{call dbo.sp_KeThuoc(?, ?, ?, ?)}")) {
            cs.setInt(1, maPhieuKham);
            cs.setInt(2, maThuoc);
            cs.setInt(3, soLuong);
            cs.setString(4, lieuDung);
            cs.execute();
        }
    }
    
    public List<DichVu> danhMucDichVu() throws Exception {
        List<DichVu> ds = new ArrayList<DichVu>();
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(
                "SELECT MaDichVu, TenDichVu, DonGia FROM dbo.DichVu ORDER BY TenDichVu");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                DichVu d = new DichVu();
                d.maDichVu = rs.getInt("MaDichVu");
                d.tenDichVu = rs.getString("TenDichVu");
                d.donGia = rs.getDouble("DonGia");
                ds.add(d);
            }
        }
        return ds;
    }

    public List<Thuoc> danhMucThuoc() throws Exception {
        List<Thuoc> ds = new ArrayList<Thuoc>();
        try (Connection c = Database.ketNoi(); PreparedStatement ps = c.prepareStatement(
                "SELECT MaThuoc, TenThuoc, DonViTinh, DonGia, SoLuongTon FROM dbo.Thuoc ORDER BY TenThuoc");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Thuoc t = new Thuoc();
                t.maThuoc = rs.getInt("MaThuoc");
                t.tenThuoc = rs.getString("TenThuoc");
                t.donViTinh = rs.getString("DonViTinh");
                t.donGia = rs.getDouble("DonGia");
                t.soLuongTon = rs.getInt("SoLuongTon");
                ds.add(t);
            }
        }
        return ds;
    }
}