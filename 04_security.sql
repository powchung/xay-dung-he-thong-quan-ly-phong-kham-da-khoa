IF DB_ID(N'QuanLyPhongKham') IS NULL
    RAISERROR(N'Chưa có database QuanLyPhongKham. Hãy chạy 03_createsql.sql trước.', 20, 1) WITH LOG;
GO

USE QuanLyPhongKham;
GO


PRINT N'[A] Dọn dẹp đối tượng của lần chạy trước';
IF OBJECT_ID(N'dbo.trg_BenhNhan_Audit', N'TR') IS NOT NULL DROP TRIGGER dbo.trg_BenhNhan_Audit;
IF OBJECT_ID(N'dbo.trg_PhieuKham_Audit', N'TR') IS NOT NULL DROP TRIGGER dbo.trg_PhieuKham_Audit;
IF OBJECT_ID(N'dbo.trg_HoaDon_Audit', N'TR') IS NOT NULL DROP TRIGGER dbo.trg_HoaDon_Audit;
IF OBJECT_ID(N'dbo.trg_ChiTietDichVu_Audit', N'TR') IS NOT NULL DROP TRIGGER dbo.trg_ChiTietDichVu_Audit;
IF OBJECT_ID(N'dbo.trg_ChiTietDonThuoc_Audit', N'TR') IS NOT NULL DROP TRIGGER dbo.trg_ChiTietDonThuoc_Audit;
GO
IF OBJECT_ID(N'dbo.vw_PhieuKham_BacSi', N'V') IS NOT NULL DROP VIEW dbo.vw_PhieuKham_BacSi;
IF OBJECT_ID(N'dbo.vw_HoaDon_KeToan', N'V') IS NOT NULL DROP VIEW dbo.vw_HoaDon_KeToan;
IF OBJECT_ID(N'dbo.vw_BenhNhan_CheMat', N'V') IS NOT NULL DROP VIEW dbo.vw_BenhNhan_CheMat;
IF OBJECT_ID(N'dbo.vw_LichHen', N'V') IS NOT NULL DROP VIEW dbo.vw_LichHen;
IF OBJECT_ID(N'dbo.vw_PhieuChuaThanhToan', N'V') IS NOT NULL DROP VIEW dbo.vw_PhieuChuaThanhToan;
IF OBJECT_ID(N'dbo.vw_TamTinhHoaDon', N'V') IS NOT NULL DROP VIEW dbo.vw_TamTinhHoaDon;
IF OBJECT_ID(N'dbo.vw_ChiTietDichVu_BacSi', N'V') IS NOT NULL DROP VIEW dbo.vw_ChiTietDichVu_BacSi;
IF OBJECT_ID(N'dbo.vw_DonThuoc_BacSi', N'V') IS NOT NULL DROP VIEW dbo.vw_DonThuoc_BacSi;
GO
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'letan01' AND type = N'S') DROP USER [letan01];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'bacsi01' AND type = N'S') DROP USER [bacsi01];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'bacsi02' AND type = N'S') DROP USER [bacsi02];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'bacsi03' AND type = N'S') DROP USER [bacsi03];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'bacsi04' AND type = N'S') DROP USER [bacsi04];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'bacsi05' AND type = N'S') DROP USER [bacsi05];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'bacsi06' AND type = N'S') DROP USER [bacsi06];
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'ketoan01' AND type = N'S') DROP USER [ketoan01];
GO
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'role_letan' AND type = N'R') DROP ROLE role_letan;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'role_bacsi' AND type = N'R') DROP ROLE role_bacsi;
IF EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'role_ketoan' AND type = N'R') DROP ROLE role_ketoan;
GO


PRINT N'[B] Tạo tài khoản đăng nhập SQL Server';
USE master;
GO
IF SUSER_ID(N'letan01') IS NOT NULL DROP LOGIN [letan01];
IF SUSER_ID(N'bacsi01') IS NOT NULL DROP LOGIN [bacsi01];
IF SUSER_ID(N'bacsi02') IS NOT NULL DROP LOGIN [bacsi02];
IF SUSER_ID(N'bacsi03') IS NOT NULL DROP LOGIN [bacsi03];
IF SUSER_ID(N'bacsi04') IS NOT NULL DROP LOGIN [bacsi04];
IF SUSER_ID(N'bacsi05') IS NOT NULL DROP LOGIN [bacsi05];
IF SUSER_ID(N'bacsi06') IS NOT NULL DROP LOGIN [bacsi06];
IF SUSER_ID(N'ketoan01') IS NOT NULL DROP LOGIN [ketoan01];
GO
CREATE LOGIN [letan01] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [bacsi01] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [bacsi02] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [bacsi03] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [bacsi04] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [bacsi05] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [bacsi06] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
CREATE LOGIN [ketoan01] WITH PASSWORD = N'Nhom30@AHTX', CHECK_POLICY = OFF, CHECK_EXPIRATION = OFF, DEFAULT_DATABASE = [QuanLyPhongKham];
GO


PRINT N'[C] Tạo người dùng database và vai trò';
USE QuanLyPhongKham;
GO
CREATE USER [letan01] FOR LOGIN [letan01] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [bacsi01] FOR LOGIN [bacsi01] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [bacsi02] FOR LOGIN [bacsi02] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [bacsi03] FOR LOGIN [bacsi03] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [bacsi04] FOR LOGIN [bacsi04] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [bacsi05] FOR LOGIN [bacsi05] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [bacsi06] FOR LOGIN [bacsi06] WITH DEFAULT_SCHEMA = dbo;
CREATE USER [ketoan01] FOR LOGIN [ketoan01] WITH DEFAULT_SCHEMA = dbo;
GO
CREATE ROLE role_letan;
CREATE ROLE role_bacsi;
CREATE ROLE role_ketoan;
GO
ALTER ROLE role_letan ADD MEMBER [letan01];
ALTER ROLE role_bacsi ADD MEMBER [bacsi01];
ALTER ROLE role_bacsi ADD MEMBER [bacsi02];
ALTER ROLE role_bacsi ADD MEMBER [bacsi03];
ALTER ROLE role_bacsi ADD MEMBER [bacsi04];
ALTER ROLE role_bacsi ADD MEMBER [bacsi05];
ALTER ROLE role_bacsi ADD MEMBER [bacsi06];
ALTER ROLE role_ketoan ADD MEMBER [ketoan01];
GO


PRINT N'[D] Thêm cột và khoá mã hoá';
IF COL_LENGTH(N'dbo.NhanVien', N'MatKhauSalt') IS NULL
    ALTER TABLE dbo.NhanVien ADD MatKhauSalt VARCHAR(64) NOT NULL CONSTRAINT DF_NhanVien_MatKhauSalt DEFAULT '';
GO
IF COL_LENGTH(N'dbo.BenhNhan', N'SoCCCD_MaHoa') IS NULL
    ALTER TABLE dbo.BenhNhan ADD SoCCCD_MaHoa VARBINARY(MAX) NULL;
GO
IF COL_LENGTH(N'dbo.BenhNhan', N'SoCCCD_MaHoa') <> -1
    ALTER TABLE dbo.BenhNhan ALTER COLUMN SoCCCD_MaHoa VARBINARY(MAX) NULL;
GO


UPDATE dbo.NhanVien
   SET MatKhauSalt = CONVERT(VARCHAR(64), HASHBYTES('SHA2_256', CONVERT(VARCHAR(50), NEWID())), 2)
 WHERE MatKhauSalt = '';
GO
UPDATE dbo.NhanVien
   SET MatKhauHash = CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', MatKhauSalt + '123456'), 2);
GO


IF NOT EXISTS (SELECT 1 FROM sys.symmetric_keys WHERE name = N'##MS_DatabaseMasterKey##')
    CREATE MASTER KEY ENCRYPTION BY PASSWORD = N'Pk@PhongKham#2026';
GO
IF NOT EXISTS (SELECT 1 FROM sys.certificates WHERE name = N'CertPhongKham')
    CREATE CERTIFICATE CertPhongKham
        WITH SUBJECT = N'Chung chi ma hoa du lieu benh nhan', EXPIRY_DATE = N'20351231';
GO
UPDATE dbo.BenhNhan
   SET SoCCCD_MaHoa = ENCRYPTBYCERT(CERT_ID(N'CertPhongKham'), SoCCCD)
 WHERE SoCCCD IS NOT NULL AND SoCCCD_MaHoa IS NULL;
GO


IF OBJECT_ID(N'dbo.NguoiDungCSDL', N'U') IS NULL
CREATE TABLE dbo.NguoiDungCSDL (
    TenDangNhap VARCHAR(50) NOT NULL CONSTRAINT PK_NguoiDungCSDL PRIMARY KEY,
    MaNV INT NOT NULL,
    GhiChu NVARCHAR(100) NULL,
    CONSTRAINT FK_NguoiDungCSDL_NhanVien FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV)
);
GO
DELETE FROM dbo.NguoiDungCSDL;
INSERT INTO dbo.NguoiDungCSDL (TenDangNhap, MaNV, GhiChu) VALUES
      (N'letan01', 7, N'Ngô Thanh Tùng - Lễ tân'),
      (N'bacsi01', 1, N'Nguyễn Văn Hùng - Bác sĩ Nội tổng quát'),
      (N'bacsi02', 3, N'Lê Quốc Bảo - Bác sĩ Tim mạch'),
      (N'bacsi03', 2, N'Trần Thị Mai - Bác sĩ Nhi khoa'),
      (N'bacsi04', 4, N'Phạm Thu Hà - Bác sĩ Da liễu'),
      (N'bacsi05', 5, N'Vũ Minh Tuấn - Bác sĩ Tai mũi họng'),
      (N'bacsi06', 6, N'Đỗ Thị Lan - Bác sĩ Sản phụ khoa'),
      (N'ketoan01', 10, N'Hoàng Thị Yến - Kế toán');
GO


CREATE OR ALTER FUNCTION dbo.fn_GiaiMaCCCD (@BanMa VARBINARY(MAX))
RETURNS VARCHAR(12)
WITH EXECUTE AS OWNER
AS
BEGIN
    RETURN CONVERT(VARCHAR(12), DECRYPTBYCERT(CERT_ID(N'CertPhongKham'), @BanMa));
END
GO
CREATE OR ALTER FUNCTION dbo.fn_MaHoaCCCD (@SoCCCD VARCHAR(12))
RETURNS VARBINARY(MAX)
WITH EXECUTE AS OWNER
AS
BEGIN
    RETURN ENCRYPTBYCERT(CERT_ID(N'CertPhongKham'), @SoCCCD);
END
GO


PRINT N'[E] Tạo các view an toàn';
GO

CREATE OR ALTER VIEW dbo.vw_BenhNhan_LeTan
AS
SELECT MaBN, HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi,
       RIGHT(SoCCCD, 4) AS BonSoCuoiCCCD,
       SoBHYT, MucHuong, TrangThai
FROM dbo.BenhNhan;
GO


CREATE OR ALTER VIEW dbo.vw_PhieuKham_BacSi
AS
SELECT p.MaPhieuKham, p.NgayKham, p.MaBN, b.HoTen AS TenBenhNhan, nv.HoTen AS TenBacSi,
       b.TienSuBenh, b.DiUng, p.TrieuChung, p.ChanDoan, p.KetLuan, p.TrangThai
FROM dbo.PhieuKham p
JOIN dbo.BenhNhan b ON b.MaBN = p.MaBN
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
WHERE IS_MEMBER(N'role_bacsi') = 0
   OR p.MaNV = ISNULL((SELECT n.MaNV FROM dbo.NguoiDungCSDL n
                        WHERE n.TenDangNhap = USER_NAME()), -1);
GO


CREATE OR ALTER VIEW dbo.vw_ChiTietDichVu_BacSi
AS
SELECT ct.MaPhieuKham, ct.MaDichVu, dv.TenDichVu, ct.SoLuong, ct.DonGia,
       ct.SoLuong * ct.DonGia AS ThanhTien
FROM dbo.ChiTietDichVu ct
JOIN dbo.DichVu dv ON dv.MaDichVu = ct.MaDichVu
JOIN dbo.PhieuKham p ON p.MaPhieuKham = ct.MaPhieuKham
WHERE IS_MEMBER(N'role_bacsi') = 0
   OR p.MaNV = ISNULL((SELECT n.MaNV FROM dbo.NguoiDungCSDL n
                        WHERE n.TenDangNhap = USER_NAME()), -1);
GO
CREATE OR ALTER VIEW dbo.vw_DonThuoc_BacSi
AS
SELECT d.MaPhieuKham, t.MaThuoc, t.TenThuoc, c.SoLuong, t.DonViTinh, t.DonGia,
       c.SoLuong * t.DonGia AS ThanhTien, c.LieuDung
FROM dbo.DonThuoc d
JOIN dbo.ChiTietDonThuoc c ON c.MaDonThuoc = d.MaDonThuoc
JOIN dbo.Thuoc t ON t.MaThuoc = c.MaThuoc
JOIN dbo.PhieuKham p ON p.MaPhieuKham = d.MaPhieuKham
WHERE IS_MEMBER(N'role_bacsi') = 0
   OR p.MaNV = ISNULL((SELECT n.MaNV FROM dbo.NguoiDungCSDL n
                        WHERE n.TenDangNhap = USER_NAME()), -1);
GO

CREATE OR ALTER VIEW dbo.vw_HoaDon_KeToan
AS
SELECT MaHoaDon, MaPhieuKham, NgayLap, TongTien, BHYTTra, BenhNhanTra, HinhThucTT, MaNV
FROM dbo.HoaDon;
GO


CREATE OR ALTER VIEW dbo.vw_BenhNhan_CheMat
AS
SELECT MaBN, HoTen, DienThoai, SoBHYT, MucHuong,
       dbo.fn_GiaiMaCCCD(SoCCCD_MaHoa) AS SoCCCD_GiaiMa
FROM dbo.BenhNhan;
GO


CREATE OR ALTER VIEW dbo.vw_LichHen
AS
SELECT l.MaLichHen, l.NgayHen, l.GioHen, l.LyDo, l.TrangThai,
       l.MaBN, b.HoTen AS TenBenhNhan, l.MaNV, nv.HoTen AS TenBacSi
FROM dbo.LichHen l
JOIN dbo.BenhNhan b ON b.MaBN = l.MaBN
JOIN dbo.NhanVien nv ON nv.MaNV = l.MaNV
WHERE IS_MEMBER(N'role_bacsi') = 0
   OR l.MaNV = ISNULL((SELECT n.MaNV FROM dbo.NguoiDungCSDL n
                        WHERE n.TenDangNhap = USER_NAME()), -1);
GO


CREATE OR ALTER VIEW dbo.vw_PhieuChuaThanhToan
AS
SELECT p.MaPhieuKham, p.MaBN, p.NgayKham, b.HoTen AS TenBenhNhan, nv.HoTen AS TenBacSi,
       (SELECT COUNT(*) FROM dbo.ChiTietDichVu ct WHERE ct.MaPhieuKham = p.MaPhieuKham) AS SoDichVu
FROM dbo.PhieuKham p
JOIN dbo.BenhNhan b ON b.MaBN = p.MaBN
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
WHERE NOT EXISTS (SELECT 1 FROM dbo.HoaDon h WHERE h.MaPhieuKham = p.MaPhieuKham);
GO


CREATE OR ALTER VIEW dbo.vw_TamTinhHoaDon
AS
SELECT p.MaPhieuKham,
       ISNULL((SELECT SUM(ct.SoLuong * ct.DonGia)
               FROM dbo.ChiTietDichVu ct WHERE ct.MaPhieuKham = p.MaPhieuKham), 0) AS TienDichVu,
       ISNULL((SELECT SUM(c.SoLuong * t.DonGia)
               FROM dbo.DonThuoc d
               JOIN dbo.ChiTietDonThuoc c ON c.MaDonThuoc = d.MaDonThuoc
               JOIN dbo.Thuoc t ON t.MaThuoc = c.MaThuoc
               WHERE d.MaPhieuKham = p.MaPhieuKham), 0) AS TienThuoc,
       b.MucHuong
FROM dbo.PhieuKham p
JOIN dbo.BenhNhan b ON b.MaBN = p.MaBN;
GO


PRINT N'[E2] Tạo thủ tục lưu trữ';
GO


CREATE OR ALTER PROCEDURE dbo.sp_TimBenhNhan_LeTan
    @TuKhoa NVARCHAR(100) = N''
AS
BEGIN
    SET NOCOUNT ON;
    SELECT MaBN, HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi,
           RIGHT(SoCCCD, 4) AS BonSoCuoiCCCD, SoBHYT, MucHuong, TrangThai
    FROM dbo.BenhNhan
    WHERE @TuKhoa = N''
       OR HoTen LIKE N'%' + @TuKhoa + N'%'
       OR DienThoai LIKE N'%' + @TuKhoa + N'%'
       OR SoCCCD = @TuKhoa
    ORDER BY HoTen;
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_ThemBenhNhan
    @HoTen NVARCHAR(100),
    @NgaySinh DATE = NULL,
    @GioiTinh NVARCHAR(10) = NULL,
    @DienThoai VARCHAR(15) = NULL,
    @DiaChi NVARCHAR(200) = NULL,
    @SoCCCD VARCHAR(12) = NULL,
    @SoBHYT VARCHAR(20) = NULL,
    @MucHuong DECIMAL(5,2) = 0,
    @MaBN INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    IF @SoCCCD IS NOT NULL AND EXISTS (SELECT 1 FROM dbo.BenhNhan WHERE SoCCCD = @SoCCCD)
    BEGIN
        RAISERROR(N'Số CCCD đã tồn tại trong hệ thống', 16, 1);
        RETURN;
    END
    INSERT INTO dbo.BenhNhan (HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi, SoCCCD, SoBHYT, MucHuong, SoCCCD_MaHoa)
    VALUES (@HoTen, @NgaySinh, @GioiTinh, @DienThoai, @DiaChi, @SoCCCD, @SoBHYT, @MucHuong,
            CASE WHEN @SoCCCD IS NULL THEN NULL ELSE dbo.fn_MaHoaCCCD(@SoCCCD) END);
    SET @MaBN = SCOPE_IDENTITY();
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_CapNhatBenhNhan_LeTan
    @MaBN INT,
    @HoTen NVARCHAR(100),
    @NgaySinh DATE = NULL,
    @GioiTinh NVARCHAR(10) = NULL,
    @DienThoai VARCHAR(15) = NULL,
    @DiaChi NVARCHAR(200) = NULL,
    @SoCCCD VARCHAR(12) = NULL,
    @SoBHYT VARCHAR(20) = NULL,
    @MucHuong DECIMAL(5,2) = 0
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT EXISTS (SELECT 1 FROM dbo.BenhNhan WHERE MaBN = @MaBN)
    BEGIN
        RAISERROR(N'Không tìm thấy bệnh nhân', 16, 1);
        RETURN;
    END
    IF @SoCCCD IS NOT NULL AND EXISTS (SELECT 1 FROM dbo.BenhNhan WHERE SoCCCD = @SoCCCD AND MaBN <> @MaBN)
    BEGIN
        RAISERROR(N'Số CCCD đã thuộc về bệnh nhân khác', 16, 1);
        RETURN;
    END
    UPDATE dbo.BenhNhan
       SET HoTen = @HoTen, NgaySinh = @NgaySinh, GioiTinh = @GioiTinh,
           DienThoai = @DienThoai, DiaChi = @DiaChi, SoBHYT = @SoBHYT, MucHuong = @MucHuong,
           SoCCCD = ISNULL(@SoCCCD, SoCCCD),
           SoCCCD_MaHoa = CASE WHEN @SoCCCD IS NULL THEN SoCCCD_MaHoa ELSE dbo.fn_MaHoaCCCD(@SoCCCD) END
     WHERE MaBN = @MaBN;
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_NgungBenhNhan
    @MaBN INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.BenhNhan SET TrangThai = N'Ngừng hoạt động' WHERE MaBN = @MaBN;
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_DoiTrangThaiLichHen
    @MaLichHen INT,
    @TrangThai NVARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;
    IF @TrangThai NOT IN (N'Chờ khám', N'Đã khám', N'Đã hủy', N'Không đến')
    BEGIN
        RAISERROR(N'Trạng thái lịch hẹn không hợp lệ', 16, 1);
        RETURN;
    END
    IF NOT EXISTS (SELECT 1 FROM dbo.LichHen WHERE MaLichHen = @MaLichHen)
    BEGIN
        RAISERROR(N'Không tìm thấy lịch hẹn', 16, 1);
        RETURN;
    END
    IF IS_MEMBER(N'role_bacsi') = 1
       AND NOT EXISTS (SELECT 1 FROM dbo.LichHen l
                       JOIN dbo.NguoiDungCSDL n ON n.MaNV = l.MaNV
                       WHERE l.MaLichHen = @MaLichHen AND n.TenDangNhap = USER_NAME())
    BEGIN
        RAISERROR(N'Lịch hẹn này không thuộc bác sĩ đang đăng nhập', 16, 1);
        RETURN;
    END
    UPDATE dbo.LichHen SET TrangThai = @TrangThai WHERE MaLichHen = @MaLichHen;
END
GO



CREATE OR ALTER PROCEDURE dbo.sp_TaoPhieuKham
    @MaLichHen INT = NULL,
    @MaBN INT = NULL,
    @MaPhieuKham INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @MaNV INT;
    SELECT @MaNV = MaNV FROM dbo.NguoiDungCSDL WHERE TenDangNhap = USER_NAME();
    IF @MaNV IS NULL OR IS_MEMBER(N'role_bacsi') = 0
    BEGIN
        RAISERROR(N'Chỉ tài khoản bác sĩ mới được tạo phiếu khám', 16, 1);
        RETURN;
    END

    IF @MaLichHen IS NOT NULL
    BEGIN
        SELECT @MaBN = MaBN FROM dbo.LichHen
        WHERE MaLichHen = @MaLichHen AND MaNV = @MaNV AND TrangThai = N'Chờ khám';
        IF @@ROWCOUNT = 0
        BEGIN
            RAISERROR(N'Không tìm thấy lịch hẹn đang chờ khám của bạn', 16, 1);
            RETURN;
        END
    END
    ELSE IF @MaBN IS NULL OR NOT EXISTS (SELECT 1 FROM dbo.BenhNhan WHERE MaBN = @MaBN)
    BEGIN
        RAISERROR(N'Không tìm thấy bệnh nhân', 16, 1);
        RETURN;
    END

    BEGIN TRY
        BEGIN TRANSACTION;
        INSERT INTO dbo.PhieuKham (MaLichHen, MaBN, MaNV, NgayKham, TrieuChung, TrangThai)
        VALUES (@MaLichHen, @MaBN, @MaNV, GETDATE(), N'', N'Đang khám');
        SET @MaPhieuKham = SCOPE_IDENTITY();
        IF @MaLichHen IS NOT NULL
            UPDATE dbo.LichHen SET TrangThai = N'Đã khám' WHERE MaLichHen = @MaLichHen;
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_CapNhatPhieuKham
    @MaPhieuKham INT,
    @TrieuChung NVARCHAR(300),
    @ChanDoan NVARCHAR(300),
    @KetLuan NVARCHAR(500)
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT EXISTS (SELECT 1 FROM dbo.PhieuKham p
                   JOIN dbo.NguoiDungCSDL n ON n.MaNV = p.MaNV
                   WHERE p.MaPhieuKham = @MaPhieuKham AND n.TenDangNhap = USER_NAME())
    BEGIN
        RAISERROR(N'Phiếu khám này không thuộc bác sĩ đang đăng nhập', 16, 1);
        RETURN;
    END
    UPDATE dbo.PhieuKham
       SET TrieuChung = @TrieuChung, ChanDoan = @ChanDoan, KetLuan = @KetLuan,
           TrangThai = N'Đã hoàn tất'
     WHERE MaPhieuKham = @MaPhieuKham;
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_ThemDichVuPhieu
    @MaPhieuKham INT, @MaDichVu INT, @SoLuong INT
AS
BEGIN
    SET NOCOUNT ON;
    IF @SoLuong IS NULL OR @SoLuong <= 0
    BEGIN RAISERROR(N'Số lượng phải lớn hơn 0', 16, 1); RETURN; END
    IF NOT EXISTS (SELECT 1 FROM dbo.PhieuKham p JOIN dbo.NguoiDungCSDL n ON n.MaNV = p.MaNV
                   WHERE p.MaPhieuKham = @MaPhieuKham AND n.TenDangNhap = USER_NAME())
    BEGIN RAISERROR(N'Phiếu khám này không thuộc bác sĩ đang đăng nhập', 16, 1); RETURN; END
    IF NOT EXISTS (SELECT 1 FROM dbo.DichVu WHERE MaDichVu = @MaDichVu)
    BEGIN RAISERROR(N'Không tìm thấy dịch vụ', 16, 1); RETURN; END

    UPDATE dbo.ChiTietDichVu SET SoLuong = SoLuong + @SoLuong
     WHERE MaPhieuKham = @MaPhieuKham AND MaDichVu = @MaDichVu;
    IF @@ROWCOUNT = 0
        INSERT INTO dbo.ChiTietDichVu (MaPhieuKham, MaDichVu, SoLuong, DonGia)
        SELECT @MaPhieuKham, @MaDichVu, @SoLuong, DonGia FROM dbo.DichVu WHERE MaDichVu = @MaDichVu;
END
GO

CREATE OR ALTER PROCEDURE dbo.sp_XoaDichVuPhieu
    @MaPhieuKham INT, @MaDichVu INT
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT EXISTS (SELECT 1 FROM dbo.PhieuKham p JOIN dbo.NguoiDungCSDL n ON n.MaNV = p.MaNV
                   WHERE p.MaPhieuKham = @MaPhieuKham AND n.TenDangNhap = USER_NAME())
    BEGIN RAISERROR(N'Phiếu khám này không thuộc bác sĩ đang đăng nhập', 16, 1); RETURN; END
    DELETE FROM dbo.ChiTietDichVu WHERE MaPhieuKham = @MaPhieuKham AND MaDichVu = @MaDichVu;
END
GO


CREATE OR ALTER PROCEDURE dbo.sp_KeThuoc
    @MaPhieuKham INT, @MaThuoc INT, @SoLuong INT, @LieuDung NVARCHAR(200) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;
    DECLARE @Ton INT, @DaKe INT, @MaDon INT, @Msg NVARCHAR(200);

    IF @SoLuong IS NULL OR @SoLuong <= 0
    BEGIN RAISERROR(N'Số lượng phải lớn hơn 0', 16, 1); RETURN; END
    IF NOT EXISTS (SELECT 1 FROM dbo.PhieuKham p JOIN dbo.NguoiDungCSDL n ON n.MaNV = p.MaNV
                   WHERE p.MaPhieuKham = @MaPhieuKham AND n.TenDangNhap = USER_NAME())
    BEGIN RAISERROR(N'Phiếu khám này không thuộc bác sĩ đang đăng nhập', 16, 1); RETURN; END

    SELECT @Ton = SoLuongTon FROM dbo.Thuoc WHERE MaThuoc = @MaThuoc;
    IF @Ton IS NULL
    BEGIN RAISERROR(N'Không tìm thấy thuốc', 16, 1); RETURN; END

    SELECT @MaDon = MaDonThuoc FROM dbo.DonThuoc WHERE MaPhieuKham = @MaPhieuKham;
    SELECT @DaKe = SoLuong FROM dbo.ChiTietDonThuoc WHERE MaDonThuoc = @MaDon AND MaThuoc = @MaThuoc;
    SET @DaKe = ISNULL(@DaKe, 0);

    IF @DaKe + @SoLuong > @Ton
    BEGIN
        SET @Msg = CONCAT(N'Số lượng kê vượt quá tồn kho (tồn ', @Ton, N', đã kê trong đơn ', @DaKe, N')');
        RAISERROR(@Msg, 16, 1);
        RETURN;
    END

    BEGIN TRY
        BEGIN TRANSACTION;
        IF @MaDon IS NULL
        BEGIN
            INSERT INTO dbo.DonThuoc (MaPhieuKham, NgayKe) VALUES (@MaPhieuKham, GETDATE());
            SET @MaDon = SCOPE_IDENTITY();
        END
        UPDATE dbo.ChiTietDonThuoc SET SoLuong = SoLuong + @SoLuong, LieuDung = @LieuDung
         WHERE MaDonThuoc = @MaDon AND MaThuoc = @MaThuoc;
        IF @@ROWCOUNT = 0
            INSERT INTO dbo.ChiTietDonThuoc (MaDonThuoc, MaThuoc, SoLuong, LieuDung)
            VALUES (@MaDon, @MaThuoc, @SoLuong, @LieuDung);
        COMMIT TRANSACTION;
    END TRY
    BEGIN CATCH
        IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
        THROW;
    END CATCH
END
GO


PRINT N'[F] Cấp quyền cho ba vai trò';


GRANT SELECT ON dbo.vw_BenhNhan_LeTan TO role_letan;
DENY SELECT ON dbo.BenhNhan (TienSuBenh, DiUng) TO role_letan;
GRANT INSERT ON dbo.BenhNhan TO role_letan;
GRANT EXECUTE ON dbo.sp_TimBenhNhan_LeTan TO role_letan;
GRANT EXECUTE ON dbo.sp_ThemBenhNhan TO role_letan;
GRANT EXECUTE ON dbo.sp_CapNhatBenhNhan_LeTan TO role_letan;
GRANT EXECUTE ON dbo.sp_NgungBenhNhan TO role_letan;
GRANT EXECUTE ON dbo.sp_DoiTrangThaiLichHen TO role_letan;
GRANT SELECT ON dbo.vw_LichHen TO role_letan;
GRANT SELECT ON dbo.LichHen TO role_letan;
GRANT INSERT ON dbo.LichHen TO role_letan;
GRANT SELECT ON dbo.DichVu TO role_letan;
GO



GRANT SELECT ON dbo.vw_PhieuKham_BacSi TO role_bacsi;
GRANT SELECT ON dbo.vw_LichHen TO role_bacsi;
GRANT SELECT ON dbo.vw_ChiTietDichVu_BacSi TO role_bacsi;
GRANT SELECT ON dbo.vw_DonThuoc_BacSi TO role_bacsi;
GRANT SELECT ON dbo.BenhNhan (MaBN, HoTen)  TO role_bacsi;
GRANT SELECT ON dbo.DichVu TO role_bacsi;
GRANT SELECT ON dbo.Thuoc TO role_bacsi;
GRANT EXECUTE ON dbo.sp_TaoPhieuKham TO role_bacsi;
GRANT EXECUTE ON dbo.sp_CapNhatPhieuKham TO role_bacsi;
GRANT EXECUTE ON dbo.sp_DoiTrangThaiLichHen TO role_bacsi;
GRANT EXECUTE ON dbo.sp_ThemDichVuPhieu TO role_bacsi;
GRANT EXECUTE ON dbo.sp_XoaDichVuPhieu TO role_bacsi;
GRANT EXECUTE ON dbo.sp_KeThuoc TO role_bacsi;
GO


GRANT SELECT ON dbo.vw_HoaDon_KeToan TO role_ketoan;
GRANT SELECT ON dbo.vw_BenhNhan_CheMat TO role_ketoan;
GRANT SELECT ON dbo.vw_DoanhThuTheoNgay TO role_ketoan;
GRANT SELECT ON dbo.vw_HoaDonDayDu TO role_ketoan;
GRANT SELECT ON dbo.vw_PhieuChuaThanhToan TO role_ketoan;
GRANT SELECT ON dbo.vw_TamTinhHoaDon TO role_ketoan;
GRANT SELECT ON dbo.vw_DoanhThuBacSi TO role_ketoan;
GRANT SELECT ON dbo.vw_DichVuChiDinhTheoNgay TO role_ketoan;
GRANT SELECT ON dbo.HoaDon TO role_ketoan;
GRANT INSERT ON dbo.HoaDon TO role_ketoan;
GRANT UPDATE ON dbo.HoaDon (TongTien, BHYTTra, BenhNhanTra, HinhThucTT) TO role_ketoan;
GRANT SELECT ON dbo.ChiTietDichVu TO role_ketoan;
GRANT SELECT ON dbo.DichVu TO role_ketoan;
GRANT EXECUTE ON dbo.sp_TaoHoaDon TO role_ketoan;
GO


PRINT N'[F4] Bảng NhatKy: không cấp quyền cho ba vai trò (chỉ quản trị đọc được).';
GO


PRINT N'[G] Tạo trigger ghi nhật ký';
GO

CREATE TRIGGER dbo.trg_BenhNhan_Audit
ON dbo.BenhNhan
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @hd NVARCHAR(20);
    IF EXISTS (SELECT 1 FROM inserted) AND EXISTS (SELECT 1 FROM deleted) SET @hd = N'SỬA';
    ELSE IF EXISTS (SELECT 1 FROM inserted) SET @hd = N'THÊM';
    ELSE SET @hd = N'XÓA';

    IF EXISTS (SELECT 1 FROM inserted)
        INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
        SELECT ORIGINAL_LOGIN(), @hd, N'BenhNhan',
               CONCAT(N'MaBN=', i.MaBN, N'; họ tên=', i.HoTen)
        FROM inserted i;
    ELSE
        INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
        SELECT ORIGINAL_LOGIN(), @hd, N'BenhNhan',
               CONCAT(N'MaBN=', d.MaBN, N'; họ tên=', d.HoTen)
        FROM deleted d;
END
GO

CREATE TRIGGER dbo.trg_PhieuKham_Audit
ON dbo.PhieuKham
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @hd NVARCHAR(20);
    IF EXISTS (SELECT 1 FROM inserted) AND EXISTS (SELECT 1 FROM deleted) SET @hd = N'SỬA';
    ELSE IF EXISTS (SELECT 1 FROM inserted) SET @hd = N'THÊM';
    ELSE SET @hd = N'XÓA';

    IF EXISTS (SELECT 1 FROM inserted)
        INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
        SELECT ORIGINAL_LOGIN(), @hd, N'PhieuKham',
               CONCAT(N'MaPhieuKham=', i.MaPhieuKham, N'; bác sĩ=', i.MaNV, N'; kết luận=', LEFT(i.KetLuan, 120))
        FROM inserted i;
    ELSE
        INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
        SELECT ORIGINAL_LOGIN(), @hd, N'PhieuKham',
               CONCAT(N'MaPhieuKham=', d.MaPhieuKham, N'; bác sĩ=', d.MaNV)
        FROM deleted d;
END
GO

CREATE TRIGGER dbo.trg_HoaDon_Audit
ON dbo.HoaDon
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @hd NVARCHAR(20);
    IF EXISTS (SELECT 1 FROM inserted) AND EXISTS (SELECT 1 FROM deleted) SET @hd = N'SỬA';
    ELSE IF EXISTS (SELECT 1 FROM inserted) SET @hd = N'THÊM';
    ELSE SET @hd = N'XÓA';

    IF EXISTS (SELECT 1 FROM inserted)
        INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
        SELECT ORIGINAL_LOGIN(), @hd, N'HoaDon',
               CONCAT(N'MaHoaDon=', i.MaHoaDon, N'; tổng tiền=', i.TongTien, N'; bệnh nhân trả=', i.BenhNhanTra)
        FROM inserted i;
    ELSE
        INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
        SELECT ORIGINAL_LOGIN(), @hd, N'HoaDon',
               CONCAT(N'MaHoaDon=', d.MaHoaDon, N'; tổng tiền=', d.TongTien)
        FROM deleted d;
END
GO

CREATE TRIGGER dbo.trg_ChiTietDichVu_Audit
ON dbo.ChiTietDichVu
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
    SELECT ORIGINAL_LOGIN(),
           CASE WHEN EXISTS (SELECT 1 FROM deleted d
                             WHERE d.MaPhieuKham = i.MaPhieuKham AND d.MaDichVu = i.MaDichVu)
                THEN N'SỬA' ELSE N'THÊM' END,
           N'ChiTietDichVu',
           CONCAT(N'MaPhieuKham=', i.MaPhieuKham, N'; MaDichVu=', i.MaDichVu, N'; SL=', i.SoLuong)
    FROM inserted i;

    INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
    SELECT ORIGINAL_LOGIN(), N'XÓA', N'ChiTietDichVu',
           CONCAT(N'MaPhieuKham=', d.MaPhieuKham, N'; MaDichVu=', d.MaDichVu)
    FROM deleted d
    WHERE NOT EXISTS (SELECT 1 FROM inserted i
                      WHERE i.MaPhieuKham = d.MaPhieuKham AND i.MaDichVu = d.MaDichVu);
END
GO

CREATE TRIGGER dbo.trg_ChiTietDonThuoc_Audit
ON dbo.ChiTietDonThuoc
AFTER INSERT, UPDATE, DELETE
AS
BEGIN
    SET NOCOUNT ON;
    INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
    SELECT ORIGINAL_LOGIN(),
           CASE WHEN EXISTS (SELECT 1 FROM deleted d
                             WHERE d.MaDonThuoc = i.MaDonThuoc AND d.MaThuoc = i.MaThuoc)
                THEN N'SỬA' ELSE N'THÊM' END,
           N'ChiTietDonThuoc',
           CONCAT(N'MaDonThuoc=', i.MaDonThuoc, N'; MaThuoc=', i.MaThuoc, N'; SL=', i.SoLuong)
    FROM inserted i;

    INSERT INTO dbo.NhatKy (TenDangNhap, HanhDong, BangTacDong, NoiDung)
    SELECT ORIGINAL_LOGIN(), N'XÓA', N'ChiTietDonThuoc',
           CONCAT(N'MaDonThuoc=', d.MaDonThuoc, N'; MaThuoc=', d.MaThuoc)
    FROM deleted d
    WHERE NOT EXISTS (SELECT 1 FROM inserted i
                      WHERE i.MaDonThuoc = d.MaDonThuoc AND i.MaThuoc = d.MaThuoc);
END
GO


PRINT N'[H] Kiểm tra kết quả';
PRINT N'--- Thành viên các vai trò (phải ra 8 dòng):';
SELECT r.name AS VaiTro, p.name AS TaiKhoan
FROM sys.database_role_members rm
JOIN sys.database_principals r ON r.principal_id = rm.role_principal_id
JOIN sys.database_principals p ON p.principal_id = rm.member_principal_id
WHERE r.name LIKE N'role[_]%'
ORDER BY r.name, p.name;

PRINT N'--- Số dòng CCCD đã mã hoá (phải là 20):';
SELECT (SELECT COUNT(*) FROM dbo.BenhNhan WHERE SoCCCD_MaHoa IS NOT NULL) AS SoDongDaMaHoa;

PRINT N'--- Trigger kiểm toán (phải ra 5 dòng):';
SELECT name AS TenTrigger FROM sys.triggers WHERE name LIKE N'trg[_]%Audit';

PRINT N'--- Ánh xạ tài khoản CSDL -> nhân viên (phải ra 8 dòng):';
SELECT TenDangNhap, MaNV, GhiChu FROM dbo.NguoiDungCSDL ORDER BY MaNV;

PRINT N'--- Thủ tục và view (phải ra 10 thủ tục + 10 view = 20 dòng):';
SELECT name AS TenDoiTuong, type_desc AS Loai FROM sys.objects
WHERE name IN (N'sp_TimBenhNhan_LeTan', N'sp_ThemBenhNhan', N'sp_CapNhatBenhNhan_LeTan', N'sp_NgungBenhNhan',
               N'sp_DoiTrangThaiLichHen', N'sp_TaoPhieuKham', N'sp_CapNhatPhieuKham',
               N'sp_ThemDichVuPhieu', N'sp_XoaDichVuPhieu', N'sp_KeThuoc',
               N'vw_BenhNhan_LeTan', N'vw_PhieuKham_BacSi', N'vw_HoaDon_KeToan', N'vw_BenhNhan_CheMat',
               N'vw_LichHen', N'vw_PhieuChuaThanhToan', N'vw_TamTinhHoaDon', N'vw_DoanhThuBacSi',
               N'vw_ChiTietDichVu_BacSi', N'vw_DonThuoc_BacSi')
ORDER BY type_desc, name;

PRINT N'--- Quyền của role_bacsi trên bảng gốc (chỉ còn BenhNhan.MaBN, BenhNhan.HoTen, DichVu, Thuoc):';
SELECT OBJECT_NAME(major_id) AS DoiTuong, COL_NAME(major_id, minor_id) AS Cot,
       permission_name AS Quyen, state_desc AS TrangThai
FROM sys.database_permissions
WHERE grantee_principal_id = DATABASE_PRINCIPAL_ID(N'role_bacsi') AND class = 1
  AND OBJECT_NAME(major_id) IN (SELECT name FROM sys.tables)
ORDER BY DoiTuong, Cot;

PRINT N'--- Giải mã thử CCCD (phải ra số, không NULL):';
SELECT TOP 3 MaBN, dbo.fn_GiaiMaCCCD(SoCCCD_MaHoa) AS SoCCCD_GiaiMa FROM dbo.BenhNhan ORDER BY MaBN;

PRINT N'--- Cùng mật khẩu 123456 nhưng salt và mã băm khác nhau:';
SELECT TOP 6 TenDangNhap, LEFT(MatKhauSalt, 20) AS Salt, LEFT(MatKhauHash, 28) AS MaBam
FROM dbo.NhanVien;

PRINT N'=== XONG PHẦN 2. Tài khoản CSDL (mật khẩu chung Nhom30@AHTX):';
PRINT N'    letan01 | bacsi01..bacsi06 | ketoan01';
GO