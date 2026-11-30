USE master;
GO
IF DB_ID(N'QuanLyPhongKham') IS NOT NULL
BEGIN
    ALTER DATABASE QuanLyPhongKham SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QuanLyPhongKham;
END
GO
CREATE DATABASE QuanLyPhongKham COLLATE Vietnamese_CI_AS;
GO
USE QuanLyPhongKham;
GO
PRINT N'Đã tạo database QuanLyPhongKham';
GO

CREATE TABLE dbo.VaiTro (
    MaVaiTro INT IDENTITY(1,1) NOT NULL,
    TenVaiTro NVARCHAR(30) NOT NULL,
    MoTa NVARCHAR(200),
    CONSTRAINT PK_VaiTro PRIMARY KEY (MaVaiTro),
    CONSTRAINT UQ_VaiTro_Ten UNIQUE (TenVaiTro)
);
GO


CREATE TABLE dbo.NhanVien (
    MaNV INT IDENTITY(1,1) NOT NULL,
    HoTen NVARCHAR(100) NOT NULL,
    ChucVu NVARCHAR(30) NOT NULL,
    ChuyenKhoa NVARCHAR(60),
    DienThoai VARCHAR(15),
    TenDangNhap VARCHAR(50) NOT NULL,
    MatKhauHash VARCHAR(200) NOT NULL,   
    MaVaiTro INT NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL CONSTRAINT DF_NhanVien_TrangThai DEFAULT N'Đang làm việc',
    CONSTRAINT PK_NhanVien PRIMARY KEY (MaNV),
    CONSTRAINT UQ_NhanVien_TenDangNhap UNIQUE (TenDangNhap),
    CONSTRAINT FK_NhanVien_VaiTro FOREIGN KEY (MaVaiTro) REFERENCES dbo.VaiTro(MaVaiTro),
    CONSTRAINT CK_NhanVien_ChucVu CHECK (ChucVu IN (N'Bác sĩ', N'Lễ tân', N'Kế toán', N'Quản trị')),
    CONSTRAINT CK_NhanVien_TrangThai CHECK (TrangThai IN (N'Đang làm việc', N'Tạm nghỉ', N'Đã nghỉ'))
);
GO


CREATE TABLE dbo.BenhNhan (
    MaBN INT IDENTITY(1,1) NOT NULL,
    HoTen NVARCHAR(100) NOT NULL,
    NgaySinh DATE,
    GioiTinh NVARCHAR(10),
    DienThoai VARCHAR(15),
    DiaChi NVARCHAR(200),
    SoCCCD VARCHAR(12),
    SoBHYT VARCHAR(20),
    MucHuong DECIMAL(5,2) NOT NULL CONSTRAINT DF_BenhNhan_MucHuong DEFAULT 0, 
    TienSuBenh NVARCHAR(500),
    DiUng NVARCHAR(300),
    TrangThai NVARCHAR(20) NOT NULL CONSTRAINT DF_BenhNhan_TrangThai DEFAULT N'Hoạt động',
    CONSTRAINT PK_BenhNhan PRIMARY KEY (MaBN),
    CONSTRAINT CK_BenhNhan_GioiTinh CHECK (GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
    CONSTRAINT CK_BenhNhan_MucHuong CHECK (MucHuong BETWEEN 0 AND 100),
    CONSTRAINT CK_BenhNhan_TrangThai CHECK (TrangThai IN (N'Hoạt động', N'Ngừng hoạt động'))
);
GO


CREATE TABLE dbo.LichHen (
    MaLichHen INT IDENTITY(1,1) NOT NULL,
    MaBN INT NOT NULL,
    MaNV INT NOT NULL,
    NgayHen DATE NOT NULL,
    GioHen TIME(0) NOT NULL,
    LyDo NVARCHAR(200) NULL,
    TrangThai NVARCHAR(20) NOT NULL CONSTRAINT DF_LichHen_TrangThai DEFAULT N'Chờ khám',
    CONSTRAINT PK_LichHen PRIMARY KEY (MaLichHen),
    CONSTRAINT FK_LichHen_BenhNhan FOREIGN KEY (MaBN) REFERENCES dbo.BenhNhan(MaBN),
    CONSTRAINT FK_LichHen_NhanVien FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV),
    CONSTRAINT CK_LichHen_TrangThai CHECK (TrangThai IN (N'Chờ khám', N'Đã khám', N'Đã hủy', N'Không đến'))
);
GO


CREATE TABLE dbo.PhieuKham (
    MaPhieuKham INT IDENTITY(1,1) NOT NULL,
    MaLichHen INT,
    MaBN INT NOT NULL,
    MaNV INT NOT NULL,  
    NgayKham DATETIME NOT NULL,
    TrieuChung NVARCHAR(300),
    ChanDoan NVARCHAR(300),
    KetLuan NVARCHAR(500),
    TrangThai NVARCHAR(20) NOT NULL CONSTRAINT DF_PhieuKham_TrangThai DEFAULT N'Đã hoàn tất',
    CONSTRAINT PK_PhieuKham PRIMARY KEY (MaPhieuKham),
    CONSTRAINT FK_PhieuKham_LichHen FOREIGN KEY (MaLichHen) REFERENCES dbo.LichHen(MaLichHen),
    CONSTRAINT FK_PhieuKham_BenhNhan FOREIGN KEY (MaBN) REFERENCES dbo.BenhNhan(MaBN),
    CONSTRAINT FK_PhieuKham_BacSi FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV)
);
GO


CREATE TABLE dbo.DichVu (
    MaDichVu INT IDENTITY(1,1) NOT NULL,
    TenDichVu NVARCHAR(100) NOT NULL,
    LoaiDichVu NVARCHAR(50),
    DonGia DECIMAL(12,2) NOT NULL,
    CONSTRAINT PK_DichVu PRIMARY KEY (MaDichVu),
    CONSTRAINT CK_DichVu_DonGia CHECK (DonGia > 0)
);
GO


CREATE TABLE dbo.ChiTietDichVu (
    MaPhieuKham INT NOT NULL,
    MaDichVu INT NOT NULL,
    SoLuong INT NOT NULL CONSTRAINT DF_CTDV_SoLuong DEFAULT 1,
    DonGia DECIMAL(12,2) NOT NULL,   
    CONSTRAINT PK_ChiTietDichVu PRIMARY KEY (MaPhieuKham, MaDichVu),
    CONSTRAINT FK_ChiTietDichVu_PhieuKham FOREIGN KEY (MaPhieuKham) REFERENCES dbo.PhieuKham(MaPhieuKham),
    CONSTRAINT FK_ChiTietDichVu_DichVu FOREIGN KEY (MaDichVu) REFERENCES dbo.DichVu(MaDichVu),
    CONSTRAINT CK_ChiTietDichVu_SoLuong CHECK (SoLuong > 0),
    CONSTRAINT CK_ChiTietDichVu_DonGia CHECK (DonGia > 0)
);
GO


CREATE TABLE dbo.Thuoc (
    MaThuoc INT IDENTITY(1,1) NOT NULL,
    TenThuoc NVARCHAR(100) NOT NULL,
    DonViTinh NVARCHAR(20),
    DonGia DECIMAL(12,2) NOT NULL,
    SoLuongTon INT NOT NULL CONSTRAINT DF_Thuoc_Ton DEFAULT 0,
    CONSTRAINT PK_Thuoc PRIMARY KEY (MaThuoc),
    CONSTRAINT CK_Thuoc_DonGia CHECK (DonGia > 0),
    CONSTRAINT CK_Thuoc_Ton CHECK (SoLuongTon >= 0)
);
GO


CREATE TABLE dbo.DonThuoc (
    MaDonThuoc INT IDENTITY(1,1) NOT NULL,
    MaPhieuKham INT NOT NULL,
    NgayKe DATETIME NOT NULL,
    LoiDan NVARCHAR(300),
    CONSTRAINT PK_DonThuoc PRIMARY KEY (MaDonThuoc),
    CONSTRAINT UQ_DonThuoc_PhieuKham UNIQUE (MaPhieuKham),
    CONSTRAINT FK_DonThuoc_PhieuKham FOREIGN KEY (MaPhieuKham) REFERENCES dbo.PhieuKham(MaPhieuKham)
);
GO


CREATE TABLE dbo.ChiTietDonThuoc (
    MaDonThuoc INT NOT NULL,
    MaThuoc INT NOT NULL,
    SoLuong INT NOT NULL,
    LieuDung NVARCHAR(200),
    CONSTRAINT PK_ChiTietDonThuoc PRIMARY KEY (MaDonThuoc, MaThuoc),
    CONSTRAINT FK_ChiTietDonThuoc_DonThuoc FOREIGN KEY (MaDonThuoc) REFERENCES dbo.DonThuoc(MaDonThuoc),
    CONSTRAINT FK_ChiTietDonThuoc_Thuoc FOREIGN KEY (MaThuoc) REFERENCES dbo.Thuoc(MaThuoc),
    CONSTRAINT CK_ChiTietDonThuoc_SoLuong CHECK (SoLuong > 0)
);
GO


CREATE TABLE dbo.HoaDon (
    MaHoaDon INT IDENTITY(1,1) NOT NULL,
    MaPhieuKham INT NOT NULL,
    MaNV INT NOT NULL,   
    NgayLap DATETIME NOT NULL,
    TongTien DECIMAL(12,2) NOT NULL,
    BHYTTra DECIMAL(12,2) NOT NULL CONSTRAINT DF_HoaDon_BHYT DEFAULT 0,
    BenhNhanTra DECIMAL(12,2) NOT NULL,
    HinhThucTT NVARCHAR(20) NOT NULL CONSTRAINT DF_HoaDon_HTTT DEFAULT N'Tiền mặt',
    CONSTRAINT PK_HoaDon PRIMARY KEY (MaHoaDon),
    CONSTRAINT UQ_HoaDon_PhieuKham UNIQUE (MaPhieuKham),
    CONSTRAINT FK_HoaDon_PhieuKham FOREIGN KEY (MaPhieuKham) REFERENCES dbo.PhieuKham(MaPhieuKham),
    CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (MaNV) REFERENCES dbo.NhanVien(MaNV),
    CONSTRAINT CK_HoaDon_SoTien CHECK (TongTien >= 0 AND BHYTTra >= 0 AND BenhNhanTra = TongTien - BHYTTra),
    CONSTRAINT CK_HoaDon_BHYT CHECK (BHYTTra <= TongTien),
    CONSTRAINT CK_HoaDon_HinhThuc CHECK (HinhThucTT IN (N'Tiền mặt', N'Chuyển khoản'))
);
GO


CREATE TABLE dbo.NhatKy (
    MaLog INT IDENTITY(1,1) NOT NULL,
    ThoiGian DATETIME NOT NULL CONSTRAINT DF_NhatKy_ThoiGian DEFAULT GETDATE(),
    TenDangNhap VARCHAR(50) NOT NULL,
    HanhDong NVARCHAR(20) NOT NULL,
    BangTacDong NVARCHAR(50),
    NoiDung NVARCHAR(500),
    CONSTRAINT PK_NhatKy PRIMARY KEY (MaLog)
);
GO


CREATE UNIQUE INDEX UX_BenhNhan_CCCD ON dbo.BenhNhan(SoCCCD) WHERE SoCCCD IS NOT NULL;
GO
CREATE UNIQUE INDEX UX_PhieuKham_LichHen ON dbo.PhieuKham(MaLichHen) WHERE MaLichHen IS NOT NULL;
GO
CREATE INDEX IX_BenhNhan_HoTen ON dbo.BenhNhan(HoTen);
CREATE INDEX IX_BenhNhan_DienThoai ON dbo.BenhNhan(DienThoai);
CREATE INDEX IX_PhieuKham_NgayKham ON dbo.PhieuKham(NgayKham);
CREATE INDEX IX_PhieuKham_MaBN ON dbo.PhieuKham(MaBN);
CREATE INDEX IX_LichHen_NgayHen ON dbo.LichHen(NgayHen);
CREATE INDEX IX_HoaDon_NgayLap ON dbo.HoaDon(NgayLap);
CREATE INDEX IX_NhatKy_ThoiGian ON dbo.NhatKy(ThoiGian);
GO
PRINT N'Đã tạo 12 bảng và chỉ mục';
GO



SET IDENTITY_INSERT dbo.VaiTro ON;
INSERT INTO dbo.VaiTro (MaVaiTro, TenVaiTro, MoTa) VALUES
      (1, N'Bác sĩ', N'Khám bệnh, chỉ định dịch vụ, kê đơn'),
      (2, N'Lễ tân', N'Tiếp nhận, hồ sơ bệnh nhân, đặt lịch hẹn'),
      (3, N'Kế toán', N'Lập hóa đơn, thu viện phí, báo cáo doanh thu'),
      (4, N'Quản trị', N'Quản lý tài khoản, danh mục và xem nhật ký');
SET IDENTITY_INSERT dbo.VaiTro OFF;
GO

SET IDENTITY_INSERT dbo.NhanVien ON;
INSERT INTO dbo.NhanVien (MaNV, HoTen, ChucVu, ChuyenKhoa, DienThoai, TenDangNhap, MatKhauHash, MaVaiTro) VALUES
      (1, N'Nguyễn Văn Hùng', N'Bác sĩ', N'Nội tổng quát', N'0903111221', N'hung.nv', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 1),
      (2, N'Trần Thị Mai', N'Bác sĩ', N'Nhi khoa', N'0903111222', N'mai.tt', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 1),
      (3, N'Lê Quốc Bảo', N'Bác sĩ', N'Tim mạch', N'0903111223', N'bao.lq', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 1),
      (4, N'Phạm Thu Hà', N'Bác sĩ', N'Da liễu', N'0903111224', N'ha.pt', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 1),
      (5, N'Vũ Minh Tuấn', N'Bác sĩ', N'Tai mũi họng', N'0903111225', N'tuan.vm', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 1),
      (6, N'Đỗ Thị Lan', N'Bác sĩ', N'Sản phụ khoa', N'0903111226', N'lan.dt', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 1),
      (7, N'Ngô Thanh Tùng', N'Lễ tân', N'', N'0903111227', N'tung.nt', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 2),
      (8, N'Bùi Thị Hồng', N'Lễ tân', N'', N'0903111228', N'hong.bt', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 2),
      (9, N'Đặng Văn Sơn', N'Lễ tân', N'', N'0903111229', N'son.dv', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 2),
      (10, N'Hoàng Thị Yến', N'Kế toán', N'', N'0903111230', N'yen.ht', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 3),
      (11, N'Trịnh Văn Lâm', N'Kế toán', N'', N'0903111231', N'lam.tv', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 3),
      (12, N'Lý Thị Ngọc', N'Quản trị', N'', N'0903111232', N'ngoc.lt', CONVERT(VARCHAR(200), HASHBYTES('SHA2_256', '123456'), 2), 4);
SET IDENTITY_INSERT dbo.NhanVien OFF;
GO

SET IDENTITY_INSERT dbo.BenhNhan ON;
INSERT INTO dbo.BenhNhan (MaBN, HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi, SoCCCD, SoBHYT, MucHuong, TienSuBenh, DiUng, TrangThai) VALUES
      (1, N'Nguyễn Thị An', N'1990-03-12', N'Nữ', N'0912345601', N'12 Lê Lợi, Hoàn Kiếm, Hà Nội', N'001090012341', N'HS4010123456701', 80, N'Viêm dạ dày (2022)', N'Penicillin', N'Hoạt động'),
      (2, N'Trần Văn Bình', N'1985-07-24', N'Nam', N'0912345602', N'45 Nguyễn Trãi, Thanh Xuân, Hà Nội', N'001085012342', NULL, 0, N'Tăng huyết áp', N'Không', N'Hoạt động'),
      (3, N'Lê Thị Cẩm', N'1998-11-02', N'Nữ', N'0912345603', N'78 Trần Duy Hưng, Cầu Giấy, Hà Nội', N'001098012343', N'HS4010123456703', 100, N'Không', N'Không', N'Hoạt động'),
      (4, N'Phạm Minh Đức', N'1979-01-19', N'Nam', N'0912345604', N'23 Tây Sơn, Đống Đa, Hà Nội', N'001079012344', N'HS4010123456704', 80, N'Đái tháo đường type 2', N'Sulfonamid', N'Hoạt động'),
      (5, N'Hoàng Thị Mai', N'2001-05-30', N'Nữ', N'0912345605', N'56 Kim Mã, Ba Đình, Hà Nội', N'001001012345', NULL, 0, N'Không', N'Không', N'Hoạt động'),
      (6, N'Vũ Văn Nam', N'1968-09-08', N'Nam', N'0912345606', N'91 Giải Phóng, Hai Bà Trưng, Hà Nội', N'001068012346', N'HS4010123456706', 95, N'COPD', N'Không', N'Hoạt động'),
      (7, N'Đặng Thu Phương', N'1993-12-15', N'Nữ', N'0912345607', N'17 Xuân Thủy, Cầu Giấy, Hà Nội', N'001093012347', N'HS4010123456707', 80, N'Không', N'Hải sản', N'Hoạt động'),
      (8, N'Bùi Quốc Thái', N'1987-04-21', N'Nam', N'0912345608', N'88 Láng Hạ, Đống Đa, Hà Nội', N'001087012348', NULL, 0, N'Sỏi thận (2020)', N'Không', N'Hoạt động'),
      (9, N'Ngô Thị Thanh', N'1995-08-03', N'Nữ', N'0912345609', N'34 Phạm Ngọc Thạch, Đống Đa, Hà Nội', N'001095012349', N'HS4010123456709', 80, N'Không', N'Không', N'Hoạt động'),
      (10, N'Đỗ Văn Toàn', N'1972-02-27', N'Nam', N'0912345610', N'62 Bà Triệu, Hai Bà Trưng, Hà Nội', N'001072012350', N'HS4010123456710', 95, N'Gan nhiễm mỡ', N'Không', N'Hoạt động'),
      (11, N'Nguyễn Thị Hồng', N'1965-06-11', N'Nữ', N'0912345611', N'5 Nguyễn Chí Thanh, Ba Đình, Hà Nội', N'001065012351', N'HS4010123456711', 100, N'Loãng xương', N'Không', N'Hoạt động'),
      (12, N'Trịnh Công Vinh', N'1999-10-07', N'Nam', N'0912345612', N'120 Võ Chí Công, Tây Hồ, Hà Nội', N'001099012352', NULL, 0, N'Không', N'Không', N'Hoạt động'),
      (13, N'Lý Thị Bích', N'1984-03-29', N'Nữ', N'0912345613', N'39 Hoàng Quốc Việt, Bắc Từ Liêm, Hà Nội', N'001084012353', N'HS4010123456713', 80, N'Thiếu máu nhẹ', N'Không', N'Hoạt động'),
      (14, N'Phan Anh Khoa', N'2015-07-14', N'Nam', N'0912345614', N'21 Trần Cung, Bắc Từ Liêm, Hà Nội', N'001015012354', N'HS4010123456714', 100, N'Không', N'Không', N'Hoạt động'),
      (15, N'Đinh Thị Lệ', N'1991-01-05', N'Nữ', N'0912345615', N'66 Đội Cấn, Ba Đình, Hà Nội', N'001091012355', N'HS4010123456715', 80, N'Không', N'Aspirin', N'Hoạt động'),
      (16, N'Cao Văn Minh', N'1958-11-22', N'Nam', N'0912345616', N'8 Quang Trung, Hà Đông, Hà Nội', N'001058012356', N'HS4010123456716', 95, N'Tăng huyết áp, COPD', N'Không', N'Hoạt động'),
      (17, N'Nguyễn Hoài Thương', N'2003-09-16', N'Nữ', N'0912345617', N'14 Nguyễn Văn Cừ, Long Biên, Hà Nội', N'001003012357', NULL, 0, N'Không', N'Không', N'Hoạt động'),
      (18, N'Trương Văn Hòa', N'1980-12-09', N'Nam', N'0912345618', N'73 Minh Khai, Hai Bà Trưng, Hà Nội', N'001080012358', N'HS4010123456718', 80, N'Viêm gan B', N'Không', N'Hoạt động'),
      (19, N'Mai Thị Hạnh', N'1996-04-18', N'Nữ', N'0912345619', N'31 Chùa Bộc, Đống Đa, Hà Nội', N'001096012359', N'HS4010123456719', 100, N'Không', N'Không', N'Hoạt động'),
      (20, N'Lê Đức Long', N'1989-08-25', N'Nam', N'0912345620', N'102 Nguyễn Xiển, Thanh Xuân, Hà Nội', N'001089012360', NULL, 0, N'Không', N'Không', N'Hoạt động');
SET IDENTITY_INSERT dbo.BenhNhan OFF;
GO

SET IDENTITY_INSERT dbo.LichHen ON;
INSERT INTO dbo.LichHen (MaLichHen, MaBN, MaNV, NgayHen, GioHen, LyDo, TrangThai) VALUES
      (1, 1, 1, N'2026-01-05', N'08:30', N'Đau thượng vị, ợ nóng', N'Đã khám'),
      (2, 2, 3, N'2026-01-05', N'09:00', N'Đau ngực khi gắng sức', N'Đã khám'),
      (3, 3, 6, N'2026-01-05', N'09:30', N'Khám thai định kỳ', N'Đã khám'),
      (4, 4, 1, N'2026-01-06', N'08:15', N'Mệt mỏi, khát nước nhiều', N'Đã khám'),
      (5, 5, 4, N'2026-01-06', N'10:00', N'Ngứa, nổi mẩn vùng tay', N'Đã khám'),
      (6, 6, 1, N'2026-01-07', N'08:45', N'Khó thở, ho có đờm', N'Đã khám'),
      (7, 7, 4, N'2026-01-07', N'09:15', N'Nổi mề đay sau ăn hải sản', N'Đã khám'),
      (8, 8, 3, N'2026-01-08', N'08:00', N'Đau lưng âm ỉ', N'Đã khám'),
      (9, 9, 6, N'2026-01-08', N'09:45', N'Rối loạn kinh nguyệt', N'Đã khám'),
      (10, 10, 1, N'2026-01-09', N'08:30', N'Đau hạ sườn phải', N'Đã khám'),
      (11, 11, 3, N'2026-01-09', N'10:15', N'Đau khớp gối', N'Đã khám'),
      (12, 12, 5, N'2026-01-10', N'08:20', N'Đau họng, ù tai', N'Đã khám'),
      (13, 13, 1, N'2026-01-10', N'09:00', N'Chóng mặt, hoa mắt', N'Đã khám'),
      (14, 14, 2, N'2026-01-10', N'09:40', N'Sốt, ho từng cơn', N'Đã khám'),
      (15, 15, 4, N'2026-01-12', N'08:30', N'Ngứa da đầu', N'Chờ khám'),
      (16, 16, 3, N'2026-01-12', N'09:00', N'Tái khám tăng huyết áp', N'Chờ khám'),
      (17, 17, 6, N'2026-01-12', N'10:30', N'Khám sức khỏe định kỳ', N'Chờ khám'),
      (18, 18, 1, N'2026-01-13', N'08:15', N'Mệt mỏi kéo dài', N'Chờ khám'),
      (19, 19, 2, N'2026-01-13', N'09:20', N'Trẻ ho, chảy mũi', N'Chờ khám'),
      (20, 20, 5, N'2026-01-13', N'10:00', N'Đau họng', N'Đã hủy'),
      (21, 1, 3, N'2026-01-14', N'08:30', N'Tái khám tim mạch', N'Đã hủy'),
      (22, 5, 4, N'2026-01-14', N'09:10', N'Tái khám da liễu', N'Không đến'),
      (23, 9, 6, N'2026-01-15', N'08:40', N'Tái khám phụ khoa', N'Không đến'),
      (24, 17, 1, N'2026-01-15', N'09:30', N'Đau bụng', N'Đã hủy');
SET IDENTITY_INSERT dbo.LichHen OFF;
GO

SET IDENTITY_INSERT dbo.PhieuKham ON;
INSERT INTO dbo.PhieuKham (MaPhieuKham, MaLichHen, MaBN, MaNV, NgayKham, TrieuChung, ChanDoan, KetLuan, TrangThai) VALUES
      (1, 1, 1, 1, N'2026-01-05T08:30:00', N'Đau thượng vị, ợ nóng', N'Viêm dạ dày trào ngược', N'Điều trị ngoại trú, hẹn tái khám sau 1 tháng', N'Đã hoàn tất'),
      (2, 2, 2, 3, N'2026-01-05T09:00:00', N'Đau ngực khi gắng sức', N'Tăng huyết áp nguyên phát', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (3, 3, 3, 6, N'2026-01-05T09:30:00', N'Khám thai định kỳ', N'Thai 16 tuần phát triển bình thường', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (4, 4, 4, 1, N'2026-01-06T08:15:00', N'Mệt mỏi, khát nước nhiều', N'Đái tháo đường type 2 kiểm soát chưa tốt', N'Điều trị ngoại trú, hẹn tái khám sau 1 tháng', N'Đã hoàn tất'),
      (5, 5, 5, 4, N'2026-01-06T10:00:00', N'Ngứa, nổi mẩn vùng tay', N'Viêm da dị ứng', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (6, 6, 6, 1, N'2026-01-07T08:45:00', N'Khó thở, ho có đờm', N'Đợt cấp COPD', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (7, 7, 7, 4, N'2026-01-07T09:15:00', N'Nổi mề đay sau ăn hải sản', N'Mề đay cấp', N'Điều trị ngoại trú, hẹn tái khám sau 1 tháng', N'Đã hoàn tất'),
      (8, 8, 8, 3, N'2026-01-08T08:00:00', N'Đau lưng âm ỉ', N'Sỏi thận phải 6mm', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (9, 9, 9, 6, N'2026-01-08T09:45:00', N'Rối loạn kinh nguyệt', N'Rối loạn kinh nguyệt', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (10, 10, 10, 1, N'2026-01-09T08:30:00', N'Đau hạ sườn phải', N'Gan nhiễm mỡ độ 2', N'Điều trị ngoại trú, hẹn tái khám sau 1 tháng', N'Đã hoàn tất'),
      (11, 11, 11, 3, N'2026-01-09T10:15:00', N'Đau khớp gối', N'Thoái hóa khớp gối độ 1', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (12, 12, 12, 5, N'2026-01-10T08:20:00', N'Đau họng, ù tai', N'Viêm họng mạn tính', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (13, 13, 13, 1, N'2026-01-10T09:00:00', N'Chóng mặt, hoa mắt', N'Thiếu máu thiếu sắt', N'Điều trị ngoại trú, hẹn tái khám sau 1 tháng', N'Đã hoàn tất'),
      (14, 14, 14, 2, N'2026-01-10T09:40:00', N'Sốt, ho từng cơn', N'Viêm phế quản cấp', N'Điều trị ngoại trú, hẹn tái khám sau 2 tuần', N'Đã hoàn tất'),
      (15, NULL, 2, 3, N'2026-01-11T08:20:00', N'Đau ngực trái', N'Rối loạn nhịp nhẹ', N'Theo dõi thêm, tái khám sau 1 tuần', N'Đã hoàn tất'),
      (16, NULL, 12, 5, N'2026-01-11T09:05:00', N'Đau họng, sốt nhẹ', N'Viêm họng cấp', N'Dùng kháng sinh 5 ngày', N'Đã hoàn tất'),
      (17, NULL, 19, 6, N'2026-01-11T10:30:00', N'Khám sức khỏe', N'Sức khỏe bình thường', N'Không cần điều trị', N'Đã hoàn tất'),
      (18, NULL, 20, 1, N'2026-01-12T08:10:00', N'Đau bụng âm ỉ', N'Viêm dạ dày cấp', N'Dùng thuốc 7 ngày', N'Đã hoàn tất'),
      (19, NULL, 15, 4, N'2026-01-12T09:50:00', N'Nổi mẩn ngứa', N'Viêm da tiếp xúc', N'Tránh dị nguyên, bôi kem', N'Đã hoàn tất'),
      (20, NULL, 8, 3, N'2026-01-12T10:20:00', N'Tức ngực khi leo cầu thang', N'Thiếu máu cơ tim nhẹ', N'Chuyển tuyến làm thêm xét nghiệm', N'Đã hoàn tất');
SET IDENTITY_INSERT dbo.PhieuKham OFF;
GO

SET IDENTITY_INSERT dbo.DichVu ON;
INSERT INTO dbo.DichVu (MaDichVu, TenDichVu, LoaiDichVu, DonGia) VALUES
      (1, N'Khám nội tổng quát', N'Khám bệnh', 150000),
      (2, N'Xét nghiệm công thức máu', N'Xét nghiệm', 120000),
      (3, N'Xét nghiệm nước tiểu', N'Xét nghiệm', 80000),
      (4, N'Siêu âm ổ bụng', N'Hình ảnh', 250000),
      (5, N'Chụp X-quang phổi', N'Hình ảnh', 180000),
      (6, N'Điện tâm đồ', N'Thăm dò chức năng', 100000),
      (7, N'Nội soi tai mũi họng', N'Thủ thuật', 300000),
      (8, N'Khám da liễu', N'Khám bệnh', 150000);
SET IDENTITY_INSERT dbo.DichVu OFF;
GO

INSERT INTO dbo.ChiTietDichVu (MaPhieuKham, MaDichVu, SoLuong, DonGia) VALUES
      (1, 1, 1, 150000),
      (2, 1, 1, 150000),
      (2, 2, 1, 120000),
      (3, 1, 1, 150000),
      (3, 4, 1, 250000),
      (4, 2, 1, 120000),
      (4, 3, 1, 80000),
      (5, 1, 1, 150000),
      (5, 6, 1, 100000),
      (6, 1, 1, 150000),
      (6, 5, 1, 180000),
      (7, 8, 1, 150000),
      (8, 1, 1, 150000),
      (8, 3, 1, 80000),
      (8, 4, 1, 250000),
      (9, 1, 1, 150000),
      (9, 2, 1, 120000),
      (10, 4, 1, 250000),
      (11, 1, 1, 150000),
      (12, 7, 1, 300000),
      (13, 1, 1, 150000),
      (13, 2, 1, 120000),
      (14, 3, 1, 80000),
      (15, 6, 1, 100000),
      (16, 1, 1, 150000),
      (16, 7, 1, 300000),
      (17, 1, 1, 150000),
      (18, 1, 1, 150000),
      (18, 2, 1, 120000),
      (19, 8, 1, 150000),
      (20, 3, 1, 80000);
GO

SET IDENTITY_INSERT dbo.Thuoc ON;
INSERT INTO dbo.Thuoc (MaThuoc, TenThuoc, DonViTinh, DonGia, SoLuongTon) VALUES
      (1, N'Paracetamol 500mg', N'Viên', 2000, 5200),
      (2, N'Amoxicillin 500mg', N'Viên', 3500, 3200),
      (3, N'Ibuprofen 400mg', N'Viên', 2500, 2100),
      (4, N'Omeprazol 20mg', N'Viên', 4000, 1800),
      (5, N'Cetirizin 10mg', N'Viên', 1500, 2400),
      (6, N'Vitamin C 500mg', N'Viên', 1000, 6000),
      (7, N'Salbutamol 2,5mg', N'Ống', 12000, 320),
      (8, N'Betadine 10%', N'Chai', 45000, 120),
      (9, N'Nước muối sinh lý 0,9%', N'Chai', 8000, 900),
      (10, N'Kem Hydrocortison 1%', N'Tuýp', 35000, 150),
      (11, N'Men tiêu hóa', N'Gói', 3000, 1200),
      (12, N'Tobramycin nhỏ mắt', N'Lọ', 28000, 200);
SET IDENTITY_INSERT dbo.Thuoc OFF;
GO

SET IDENTITY_INSERT dbo.DonThuoc ON;
INSERT INTO dbo.DonThuoc (MaDonThuoc, MaPhieuKham, NgayKe, LoiDan) VALUES
      (1, 1, N'2026-01-05T08:30:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (2, 2, N'2026-01-05T09:00:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (3, 3, N'2026-01-05T09:30:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (4, 4, N'2026-01-06T08:15:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (5, 5, N'2026-01-06T10:00:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (6, 6, N'2026-01-07T08:45:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (7, 7, N'2026-01-07T09:15:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (8, 8, N'2026-01-08T08:00:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (9, 9, N'2026-01-08T09:45:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (10, 10, N'2026-01-09T08:30:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (11, 11, N'2026-01-09T10:15:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (12, 12, N'2026-01-10T08:20:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (13, 13, N'2026-01-10T09:00:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (14, 14, N'2026-01-10T09:40:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (15, 15, N'2026-01-11T08:20:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (16, 16, N'2026-01-11T09:05:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày'),
      (17, 18, N'2026-01-12T08:10:00', N'Uống thuốc đúng liều, tái khám nếu không đỡ sau 5 ngày');
SET IDENTITY_INSERT dbo.DonThuoc OFF;
GO

INSERT INTO dbo.ChiTietDonThuoc (MaDonThuoc, MaThuoc, SoLuong, LieuDung) VALUES
      (1, 5, 10, N'Nhỏ mắt 1 giọt x 3 lần/ngày'),
      (1, 4, 14, N'Nhỏ mắt 1 giọt x 3 lần/ngày'),
      (1, 11, 20, N'Nhỏ mắt 1 giọt x 3 lần/ngày'),
      (2, 1, 10, N'Uống 1 viên x 3 lần/ngày'),
      (2, 3, 14, N'Uống 1 gói x 2 lần/ngày'),
      (3, 6, 10, N'Uống 1 viên/ngày vào buổi sáng'),
      (4, 1, 10, N'Uống 1 viên x 3 lần/ngày'),
      (4, 2, 14, N'Bôi ngoài da ngày 2 lần'),
      (5, 5, 10, N'Nhỏ mắt 1 giọt x 3 lần/ngày'),
      (5, 10, 14, N'Bôi ngoài da ngày 2 lần'),
      (6, 7, 10, N'Ngậm 1 viên khi đau'),
      (6, 2, 14, N'Bôi ngoài da ngày 2 lần'),
      (7, 5, 10, N'Nhỏ mắt 1 giọt x 3 lần/ngày'),
      (7, 1, 14, N'Uống 2 viên x 2 lần/ngày sau ăn'),
      (8, 1, 10, N'Uống 1 viên x 3 lần/ngày'),
      (8, 2, 14, N'Bôi ngoài da ngày 2 lần'),
      (8, 3, 20, N'Nhỏ mắt 1 giọt x 3 lần/ngày'),
      (9, 6, 10, N'Uống 1 viên/ngày vào buổi sáng'),
      (9, 2, 14, N'Bôi ngoài da ngày 2 lần'),
      (10, 4, 10, N'Uống 1 gói x 2 lần/ngày'),
      (10, 11, 14, N'Uống 1 gói x 2 lần/ngày'),
      (11, 1, 10, N'Uống 1 viên x 3 lần/ngày'),
      (11, 11, 14, N'Uống 1 gói x 2 lần/ngày'),
      (12, 2, 10, N'Uống 2 viên x 2 lần/ngày sau ăn'),
      (12, 1, 14, N'Uống 2 viên x 2 lần/ngày sau ăn'),
      (13, 6, 10, N'Uống 1 viên/ngày vào buổi sáng'),
      (13, 1, 14, N'Uống 2 viên x 2 lần/ngày sau ăn'),
      (14, 2, 10, N'Uống 2 viên x 2 lần/ngày sau ăn'),
      (14, 5, 14, N'Uống 1 viên/ngày vào buổi sáng'),
      (15, 1, 10, N'Uống 1 viên x 3 lần/ngày'),
      (16, 2, 10, N'Uống 2 viên x 2 lần/ngày sau ăn'),
      (16, 3, 14, N'Uống 1 gói x 2 lần/ngày'),
      (17, 4, 10, N'Uống 1 gói x 2 lần/ngày'),
      (17, 11, 14, N'Uống 1 gói x 2 lần/ngày');
GO

SET IDENTITY_INSERT dbo.HoaDon ON;
INSERT INTO dbo.HoaDon (MaHoaDon, MaPhieuKham, MaNV, NgayLap, TongTien, BHYTTra, BenhNhanTra, HinhThucTT) VALUES
      (1, 1, 10, N'2026-01-05T08:30:00', 281000, 224800, 56200, N'Tiền mặt'),
      (2, 2, 11, N'2026-01-05T09:00:00', 325000, 0, 325000, N'Tiền mặt'),
      (3, 3, 10, N'2026-01-05T09:30:00', 410000, 410000, 0, N'Chuyển khoản'),
      (4, 4, 11, N'2026-01-06T08:15:00', 269000, 215200, 53800, N'Tiền mặt'),
      (5, 5, 10, N'2026-01-06T10:00:00', 755000, 0, 755000, N'Tiền mặt'),
      (6, 6, 11, N'2026-01-07T08:45:00', 499000, 474050, 24950, N'Chuyển khoản'),
      (7, 7, 10, N'2026-01-07T09:15:00', 193000, 154400, 38600, N'Tiền mặt'),
      (8, 8, 11, N'2026-01-08T08:00:00', 599000, 0, 599000, N'Tiền mặt'),
      (9, 9, 10, N'2026-01-08T09:45:00', 329000, 263200, 65800, N'Chuyển khoản'),
      (10, 10, 11, N'2026-01-09T08:30:00', 332000, 315400, 16600, N'Tiền mặt'),
      (11, 11, 10, N'2026-01-09T10:15:00', 212000, 212000, 0, N'Tiền mặt'),
      (12, 12, 11, N'2026-01-10T08:20:00', 363000, 0, 363000, N'Chuyển khoản'),
      (13, 13, 10, N'2026-01-10T09:00:00', 308000, 246400, 61600, N'Tiền mặt'),
      (14, 14, 11, N'2026-01-10T09:40:00', 136000, 136000, 0, N'Tiền mặt'),
      (15, 15, 10, N'2026-01-11T08:20:00', 120000, 0, 120000, N'Chuyển khoản'),
      (16, 16, 11, N'2026-01-11T09:05:00', 520000, 0, 520000, N'Tiền mặt'),
      (17, 17, 10, N'2026-01-11T10:30:00', 150000, 150000, 0, N'Tiền mặt'),
      (18, 18, 11, N'2026-01-12T08:10:00', 352000, 0, 352000, N'Chuyển khoản'),
      (19, 19, 10, N'2026-01-12T09:50:00', 150000, 120000, 30000, N'Tiền mặt'),
      (20, 20, 11, N'2026-01-12T10:20:00', 80000, 0, 80000, N'Tiền mặt');
SET IDENTITY_INSERT dbo.HoaDon OFF;
GO

SET IDENTITY_INSERT dbo.NhatKy ON;
INSERT INTO dbo.NhatKy (MaLog, ThoiGian, TenDangNhap, HanhDong, BangTacDong, NoiDung) VALUES
      (1, N'2026-01-05T08:00:00', N'hung.nv', N'ĐĂNG NHẬP', N'NhanVien', N'Đăng nhập hệ thống'),
      (2, N'2026-01-05T09:07:00', N'mai.tt', N'XEM', N'BenhNhan', N'Mở hồ sơ bệnh nhân'),
      (3, N'2026-01-05T10:14:00', N'bao.lq', N'THÊM', N'BenhNhan', N'Tạo hồ sơ bệnh nhân mới'),
      (4, N'2026-01-05T11:21:00', N'tung.nt', N'SỬA', N'PhieuKham', N'Cập nhật chẩn đoán'),
      (5, N'2026-01-06T12:28:00', N'hong.bt', N'XEM', N'HoaDon', N'Xem hóa đơn'),
      (6, N'2026-01-06T13:35:00', N'yen.ht', N'THÊM', N'HoaDon', N'Lập hóa đơn'),
      (7, N'2026-01-06T14:42:00', N'lam.tv', N'SỬA', N'LichHen', N'Đổi trạng thái lịch hẹn'),
      (8, N'2026-01-06T15:49:00', N'ngoc.lt', N'XEM', N'BenhNhan', N'Tra cứu bệnh nhân theo số điện thoại'),
      (9, N'2026-01-07T16:56:00', N'hung.nv', N'ĐĂNG NHẬP', N'NhanVien', N'Đăng nhập hệ thống'),
      (10, N'2026-01-07T08:03:00', N'mai.tt', N'XEM', N'BenhNhan', N'Mở hồ sơ bệnh nhân'),
      (11, N'2026-01-07T09:10:00', N'bao.lq', N'THÊM', N'BenhNhan', N'Tạo hồ sơ bệnh nhân mới'),
      (12, N'2026-01-07T10:17:00', N'tung.nt', N'SỬA', N'PhieuKham', N'Cập nhật chẩn đoán'),
      (13, N'2026-01-08T11:24:00', N'hong.bt', N'XEM', N'HoaDon', N'Xem hóa đơn'),
      (14, N'2026-01-08T12:31:00', N'yen.ht', N'THÊM', N'HoaDon', N'Lập hóa đơn'),
      (15, N'2026-01-08T13:38:00', N'lam.tv', N'SỬA', N'LichHen', N'Đổi trạng thái lịch hẹn'),
      (16, N'2026-01-08T14:45:00', N'ngoc.lt', N'XEM', N'BenhNhan', N'Tra cứu bệnh nhân theo số điện thoại'),
      (17, N'2026-01-09T15:52:00', N'hung.nv', N'ĐĂNG NHẬP', N'NhanVien', N'Đăng nhập hệ thống'),
      (18, N'2026-01-09T16:59:00', N'mai.tt', N'XEM', N'BenhNhan', N'Mở hồ sơ bệnh nhân'),
      (19, N'2026-01-09T08:06:00', N'bao.lq', N'THÊM', N'BenhNhan', N'Tạo hồ sơ bệnh nhân mới'),
      (20, N'2026-01-09T09:13:00', N'tung.nt', N'SỬA', N'PhieuKham', N'Cập nhật chẩn đoán');
SET IDENTITY_INSERT dbo.NhatKy OFF;
GO


CREATE VIEW dbo.vw_HoaDonDayDu AS
SELECT h.MaHoaDon, h.NgayLap, b.MaBN, b.HoTen AS TenBenhNhan,
       nv.HoTen AS NhanVienLap, h.TongTien, h.BHYTTra, h.BenhNhanTra, h.HinhThucTT
FROM dbo.HoaDon h
JOIN dbo.PhieuKham p ON p.MaPhieuKham = h.MaPhieuKham
JOIN dbo.BenhNhan  b ON b.MaBN = p.MaBN
JOIN dbo.NhanVien nv ON nv.MaNV = h.MaNV;
GO


CREATE VIEW dbo.vw_BenhNhan_LeTan AS
SELECT MaBN, HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi, SoCCCD, SoBHYT, MucHuong, TrangThai
FROM dbo.BenhNhan;
GO


CREATE VIEW dbo.vw_DoanhThuTheoNgay AS
SELECT CAST(NgayLap AS DATE) AS Ngay,
       COUNT(*) AS SoHoaDon,
       SUM(TongTien) AS DoanhThu,
       SUM(BHYTTra) AS BaoHiemTra,
       SUM(BenhNhanTra) AS BenhNhanTra
FROM dbo.HoaDon
GROUP BY CAST(NgayLap AS DATE);
GO

CREATE VIEW dbo.vw_DoanhThuBacSi AS
SELECT CAST(h.NgayLap AS DATE) AS NgayLap,
       nv.MaNV,
       nv.HoTen AS BacSi,
       nv.ChuyenKhoa,
       COUNT(*) AS SoPhieu,
       SUM(h.TongTien) AS DoanhThu
FROM dbo.HoaDon h
JOIN dbo.PhieuKham p ON p.MaPhieuKham = h.MaPhieuKham
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
GROUP BY CAST(h.NgayLap AS DATE), nv.MaNV, nv.HoTen, nv.ChuyenKhoa;
GO

CREATE VIEW dbo.vw_DichVuChiDinhTheoNgay AS
SELECT CAST(p.NgayKham AS DATE) AS Ngay,
       dv.MaDichVu,
       dv.TenDichVu,
       COUNT(*) AS SoLan,
       SUM(ct.SoLuong * ct.DonGia) AS DoanhThu
FROM dbo.ChiTietDichVu ct
JOIN dbo.PhieuKham p ON p.MaPhieuKham = ct.MaPhieuKham
JOIN dbo.DichVu dv ON dv.MaDichVu = ct.MaDichVu
GROUP BY CAST(p.NgayKham AS DATE), dv.MaDichVu, dv.TenDichVu;
GO

CREATE VIEW dbo.vw_ThuocSapHet AS
SELECT MaThuoc, TenThuoc, DonViTinh, SoLuongTon, DonGia
FROM dbo.Thuoc
WHERE SoLuongTon < 500;
GO


IF OBJECT_ID(N'dbo.sp_ThemBenhNhan', N'P') IS NOT NULL DROP PROCEDURE dbo.sp_ThemBenhNhan;
GO
CREATE PROCEDURE dbo.sp_ThemBenhNhan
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
    INSERT INTO dbo.BenhNhan (HoTen, NgaySinh, GioiTinh, DienThoai, DiaChi, SoCCCD, SoBHYT, MucHuong)
    VALUES (@HoTen, @NgaySinh, @GioiTinh, @DienThoai, @DiaChi, @SoCCCD, @SoBHYT, @MucHuong);
    SET @MaBN = SCOPE_IDENTITY();
END
GO

IF OBJECT_ID(N'dbo.sp_TaoHoaDon', N'P') IS NOT NULL DROP PROCEDURE dbo.sp_TaoHoaDon;
GO
CREATE PROCEDURE dbo.sp_TaoHoaDon
    @MaPhieuKham INT,
    @MaNVKeToan  INT
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT EXISTS (SELECT 1 FROM dbo.PhieuKham WHERE MaPhieuKham = @MaPhieuKham)
    BEGIN
        RAISERROR(N'Không tìm thấy phiếu khám', 16, 1);
        RETURN;
    END

    DECLARE @TienDichVu DECIMAL(12,2) =
        ISNULL((SELECT SUM(SoLuong * DonGia) FROM dbo.ChiTietDichVu WHERE MaPhieuKham = @MaPhieuKham), 0);

    DECLARE @TienThuoc DECIMAL(12,2) =
        ISNULL((SELECT SUM(ct.SoLuong * t.DonGia)
                FROM dbo.DonThuoc d
                JOIN dbo.ChiTietDonThuoc ct ON ct.MaDonThuoc = d.MaDonThuoc
                JOIN dbo.Thuoc t ON t.MaThuoc = ct.MaThuoc
                WHERE d.MaPhieuKham = @MaPhieuKham), 0);

    DECLARE @Tong  DECIMAL(12,2) = @TienDichVu + @TienThuoc;
    DECLARE @Muc   DECIMAL(5,2)  = ISNULL((SELECT b.MucHuong
                                           FROM dbo.PhieuKham p
                                           JOIN dbo.BenhNhan b ON b.MaBN = p.MaBN
                                           WHERE p.MaPhieuKham = @MaPhieuKham), 0);
    DECLARE @BHYT  DECIMAL(12,2) = FLOOR(@Tong * @Muc / 100.0);
    DECLARE @BNTra DECIMAL(12,2) = @Tong - @BHYT;

    IF EXISTS (SELECT 1 FROM dbo.HoaDon WHERE MaPhieuKham = @MaPhieuKham)
        UPDATE dbo.HoaDon
           SET TongTien = @Tong, BHYTTra = @BHYT, BenhNhanTra = @BNTra, NgayLap = GETDATE()
         WHERE MaPhieuKham = @MaPhieuKham;
    ELSE
        INSERT INTO dbo.HoaDon (MaPhieuKham, MaNV, NgayLap, TongTien, BHYTTra, BenhNhanTra, HinhThucTT)
        VALUES (@MaPhieuKham, @MaNVKeToan, GETDATE(), @Tong, @BHYT, @BNTra, N'Tiền mặt');

    SELECT @MaPhieuKham AS MaPhieuKham, @TienDichVu AS TienDichVu, @TienThuoc AS TienThuoc,
           @Tong AS TongTien, @BHYT AS BHYTTra, @BNTra AS BenhNhanTra;
END
GO

IF OBJECT_ID(N'dbo.sp_ThongKeDoanhThu', N'P') IS NOT NULL DROP PROCEDURE dbo.sp_ThongKeDoanhThu;
GO
CREATE PROCEDURE dbo.sp_ThongKeDoanhThu
    @TuNgay DATE,
    @DenNgay DATE
AS
BEGIN
    SET NOCOUNT ON;
    SELECT CAST(h.NgayLap AS DATE) AS Ngay,
           COUNT(*) AS SoHoaDon,
           SUM(h.TongTien) AS DoanhThu,
           SUM(h.BHYTTra) AS BaoHiemTra,
           SUM(h.BenhNhanTra) AS ThuTuBenhNhan
    FROM dbo.HoaDon h
    WHERE CAST(h.NgayLap AS DATE) BETWEEN @TuNgay AND @DenNgay
    GROUP BY CAST(h.NgayLap AS DATE)
    ORDER BY Ngay;
END
GO
PRINT N'Đã tạo 4 view và 3 stored procedure';
GO

-- Danh sách bệnh nhân kèm số lần khám (LEFT JOIN + GROUP BY) 
SELECT b.MaBN, b.HoTen, b.DienThoai,
       COUNT(p.MaPhieuKham) AS SoLanKham,
       CONVERT(VARCHAR(10), MAX(p.NgayKham), 103) AS LanKhamGanNhat
FROM dbo.BenhNhan b
LEFT JOIN dbo.PhieuKham p ON p.MaBN = b.MaBN
GROUP BY b.MaBN, b.HoTen, b.DienThoai
ORDER BY SoLanKham DESC, b.HoTen;
GO

-- Tìm bệnh nhân theo tên hoặc số điện thoại (LIKE) 
DECLARE @TuKhoa NVARCHAR(50) = N'Nguyễn';
SELECT MaBN, HoTen, NgaySinh, DienThoai, DiaChi
FROM dbo.BenhNhan
WHERE HoTen LIKE N'%' + @TuKhoa + N'%' OR DienThoai LIKE '%' + @TuKhoa + '%'
ORDER BY HoTen;
-- Đổi @TuKhoa thành N'0912' để thử tìm theo số điện thoại
GO

-- Lịch hẹn kèm bệnh nhân và bác sĩ (JOIN 3 bảng) 
SELECT l.MaLichHen, CONVERT(VARCHAR(10), l.NgayHen, 103) AS NgayHen, l.GioHen,
       b.HoTen AS BenhNhan, nv.HoTen AS BacSi, l.LyDo, l.TrangThai
FROM dbo.LichHen l
JOIN dbo.BenhNhan b ON b.MaBN = l.MaBN
JOIN dbo.NhanVien nv ON nv.MaNV = l.MaNV
WHERE l.TrangThai = N'Chờ khám'
ORDER BY l.NgayHen, l.GioHen;
GO

-- Phiếu khám đầy đủ thông tin bệnh nhân và bác sĩ 
SELECT p.MaPhieuKham, CONVERT(VARCHAR(16), p.NgayKham, 103) AS NgayKham,
       b.HoTen AS BenhNhan, nv.HoTen AS BacSi, p.ChanDoan, p.KetLuan
FROM dbo.PhieuKham p
JOIN dbo.BenhNhan b  ON b.MaBN = p.MaBN
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
ORDER BY p.NgayKham;
GO

-- Chi tiết dịch vụ của một phiếu khám 
SELECT ct.MaPhieuKham, dv.TenDichVu, dv.LoaiDichVu, ct.SoLuong,
       ct.DonGia, ct.SoLuong * ct.DonGia AS ThanhTien
FROM dbo.ChiTietDichVu ct
JOIN dbo.DichVu dv ON dv.MaDichVu = ct.MaDichVu
WHERE ct.MaPhieuKham = 2;
GO

-- Đơn thuốc đầy đủ của một phiếu khám (JOIN 3 bảng) 
SELECT d.MaDonThuoc, p.MaPhieuKham, b.HoTen AS BenhNhan, t.TenThuoc,
       ct.SoLuong, t.DonViTinh, t.DonGia, ct.SoLuong * t.DonGia AS ThanhTien, ct.LieuDung
FROM dbo.DonThuoc d
JOIN dbo.PhieuKham p ON p.MaPhieuKham = d.MaPhieuKham
JOIN dbo.BenhNhan b ON b.MaBN = p.MaBN
JOIN dbo.ChiTietDonThuoc ct ON ct.MaDonThuoc = d.MaDonThuoc
JOIN dbo.Thuoc t ON t.MaThuoc = ct.MaThuoc
WHERE d.MaPhieuKham = 1;
GO

-- Tổng tiền dịch vụ theo từng phiếu khám (GROUP BY + HAVING) 
SELECT ct.MaPhieuKham, SUM(ct.SoLuong * ct.DonGia) AS TienDichVu, COUNT(*) AS SoDichVu
FROM dbo.ChiTietDichVu ct
GROUP BY ct.MaPhieuKham
HAVING SUM(ct.SoLuong * ct.DonGia) > 200000
ORDER BY TienDichVu DESC;
GO

-- Tổng tiền thuốc theo từng phiếu khám 
SELECT d.MaPhieuKham, SUM(ct.SoLuong * t.DonGia) AS TienThuoc, COUNT(*) AS SoLoaiThuoc
FROM dbo.DonThuoc d
JOIN dbo.ChiTietDonThuoc ct ON ct.MaDonThuoc = d.MaDonThuoc
JOIN dbo.Thuoc t ON t.MaThuoc = ct.MaThuoc
GROUP BY d.MaPhieuKham
ORDER BY TienThuoc DESC;
GO

-- Hóa đơn đầy đủ (dùng view ở Phần 3) 
SELECT * FROM dbo.vw_HoaDonDayDu
ORDER BY NgayLap, MaHoaDon;
GO

-- Doanh thu theo ngày 
SELECT * FROM dbo.vw_DoanhThuTheoNgay ORDER BY Ngay;
GO

-- Doanh thu theo tháng (dùng YEAR/MONTH) 
SELECT YEAR(NgayLap) AS Nam, MONTH(NgayLap) AS Thang,
       COUNT(*) AS SoHoaDon, SUM(TongTien) AS DoanhThu, SUM(BHYTTra) AS BaoHiemTra
FROM dbo.HoaDon
GROUP BY YEAR(NgayLap), MONTH(NgayLap)
ORDER BY Nam, Thang;
GO

-- Doanh thu theo bác sĩ điều trị 
SELECT nv.MaNV, nv.HoTen AS BacSi, nv.ChuyenKhoa,
       COUNT(*) AS SoPhieuKham, SUM(h.TongTien) AS DoanhThu
FROM dbo.HoaDon h
JOIN dbo.PhieuKham p ON p.MaPhieuKham = h.MaPhieuKham
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
GROUP BY nv.MaNV, nv.HoTen, nv.ChuyenKhoa
ORDER BY DoanhThu DESC;
GO

-- Top 5 dịch vụ được chỉ định nhiều nhất 
SELECT TOP 5 dv.TenDichVu, dv.LoaiDichVu, COUNT(*) AS SoLanChiDinh,
       SUM(ct.SoLuong * ct.DonGia) AS DoanhThu
FROM dbo.ChiTietDichVu ct
JOIN dbo.DichVu dv ON dv.MaDichVu = ct.MaDichVu
GROUP BY dv.TenDichVu, dv.LoaiDichVu
ORDER BY SoLanChiDinh DESC;
GO

-- Top 5 chẩn đoán phổ biến 
SELECT TOP 5 ChanDoan, COUNT(*) AS SoCa
FROM dbo.PhieuKham
WHERE ChanDoan IS NOT NULL
GROUP BY ChanDoan
ORDER BY SoCa DESC;
GO

-- Bệnh nhân chưa từng đi khám (NOT EXISTS) 
SELECT b.MaBN, b.HoTen, b.DienThoai, b.TrangThai
FROM dbo.BenhNhan b
WHERE NOT EXISTS (SELECT 1 FROM dbo.PhieuKham p WHERE p.MaBN = b.MaBN)
ORDER BY b.HoTen;
GO

-- Bệnh nhân có tổng chi phí trên mức trung bình (truy vấn con) 
SELECT b.MaBN, b.HoTen, SUM(h.TongTien) AS TongChiPhi
FROM dbo.HoaDon h
JOIN dbo.PhieuKham p ON p.MaPhieuKham = h.MaPhieuKham
JOIN dbo.BenhNhan b ON b.MaBN = p.MaBN
GROUP BY b.MaBN, b.HoTen
HAVING SUM(h.TongTien) > (SELECT AVG(TongTien) FROM dbo.HoaDon)
ORDER BY TongChiPhi DESC;
GO

-- Bác sĩ có doanh thu cao hơn mức trung bình của phòng khám 
SELECT nv.HoTen AS BacSi, SUM(h.TongTien) AS DoanhThu
FROM dbo.HoaDon h
JOIN dbo.PhieuKham p ON p.MaPhieuKham = h.MaPhieuKham
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
GROUP BY nv.HoTen
HAVING SUM(h.TongTien) > (SELECT AVG(DoanhThu) FROM dbo.vw_DoanhThuTheoNgay)
ORDER BY DoanhThu DESC;
GO

-- Khoảng cách giữa hai lần khám của cùng bệnh nhân (hàm cửa sổ LAG)
WITH LichSu AS (
    SELECT MaBN, NgayKham,
           LAG(NgayKham) OVER (PARTITION BY MaBN ORDER BY NgayKham) AS LanKhamTruoc
    FROM dbo.PhieuKham
)
SELECT b.MaBN, b.HoTen,
       CONVERT(VARCHAR(10), l.LanKhamTruoc, 103) AS LanKhamTruoc,
       CONVERT(VARCHAR(10), l.NgayKham, 103) AS LanKhamNay,
       DATEDIFF(DAY, l.LanKhamTruoc, l.NgayKham) AS SoNgayCach
FROM LichSu l
JOIN dbo.BenhNhan b ON b.MaBN = l.MaBN
WHERE l.LanKhamTruoc IS NOT NULL
ORDER BY SoNgayCach;
GO

-- Thuốc sắp hết và giá trị tồn kho 
SELECT MaThuoc, TenThuoc, DonViTinh, SoLuongTon, DonGia,
       SoLuongTon * DonGia AS GiaTriTon
FROM dbo.Thuoc
WHERE SoLuongTon < 500
ORDER BY SoLuongTon;
GO

-- Xếp hạng bác sĩ theo doanh thu (RANK) 
SELECT nv.HoTen AS BacSi, COUNT(*) AS SoPhieu, SUM(h.TongTien) AS DoanhThu,
       RANK() OVER (ORDER BY SUM(h.TongTien) DESC) AS XepHang
FROM dbo.HoaDon h
JOIN dbo.PhieuKham p ON p.MaPhieuKham = h.MaPhieuKham
JOIN dbo.NhanVien nv ON nv.MaNV = p.MaNV
GROUP BY nv.HoTen
ORDER BY XepHang;
GO


SELECT 'VaiTro' AS Bang, COUNT(*) AS SoDong FROM dbo.VaiTro
UNION ALL SELECT 'NhanVien', COUNT(*) FROM dbo.NhanVien
UNION ALL SELECT 'BenhNhan', COUNT(*) FROM dbo.BenhNhan
UNION ALL SELECT 'LichHen', COUNT(*) FROM dbo.LichHen
UNION ALL SELECT 'PhieuKham', COUNT(*) FROM dbo.PhieuKham
UNION ALL SELECT 'DichVu', COUNT(*) FROM dbo.DichVu
UNION ALL SELECT 'ChiTietDichVu', COUNT(*) FROM dbo.ChiTietDichVu
UNION ALL SELECT 'Thuoc', COUNT(*) FROM dbo.Thuoc
UNION ALL SELECT 'DonThuoc', COUNT(*) FROM dbo.DonThuoc
UNION ALL SELECT 'ChiTietDonThuoc', COUNT(*) FROM dbo.ChiTietDonThuoc
UNION ALL SELECT 'HoaDon', COUNT(*) FROM dbo.HoaDon
UNION ALL SELECT 'NhatKy', COUNT(*) FROM dbo.NhatKy;
GO

SELECT SUM(TongTien) AS TongDoanhThu, SUM(BHYTTra) AS TongBHYT, SUM(BenhNhanTra) AS TongBenhNhanTra
FROM dbo.HoaDon;
GO

PRINT N'HOÀN TẤT. Database QuanLyPhongKham đã sẵn sàng.';
GO
