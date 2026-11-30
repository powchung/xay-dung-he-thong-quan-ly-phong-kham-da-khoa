# Xây dựng Hệ thống Phòng khám Đa khoa
Đồ án môn Cơ sở Dữ liệu và Lập trình Hướng đối tượng - mã nhóm N24DCAT003

Ứng dụng desktop quản lý phòng khám, xây dựng bằng Java Swing và SQL Server.

![Màn hình đăng nhập](src/vn/phongkham/resources/dangnhap1.jpg)

## Chức năng chính

- Quản lý bệnh nhân và lịch hẹn.
- Khám bệnh, kê đơn thuốc, lập hóa đơn và ghi nhận thanh toán.
- Quản lý tài khoản và phân quyền theo vai trò nhân viên.
- Xem báo cáo, thống kê và các chức năng bảo mật cơ sở dữ liệu.

## Công nghệ sử dụng

- JDK 27
- Java Swing
- Microsoft SQL Server
- JDBC Driver for SQL Server (đã có trong thư mục `lib`)

## Thành viên nhóm

| Mã sinh viên | Họ tên | Vai trò |
|---|---|---|
| N24DCAT083 | Trần Thị Thùy Trang | Trưởng nhóm |
| N24DCAT003 | Trần Hoài Ân | Thành viên |
| N24DCAT034 | Huỳnh Gia Huy | Thành viên |
| N24DCAT092 | Lâm Minh Xuân | Thành viên |

---

## Cấu trúc project

```text
QuanLyPhongKham/
├── src/
│   └── vn/phongkham/        
│       └── resources/    
├── lib/                 
├── 03_createsql.sql       
├── 04_security.sql        
├── db.properties           
├── run.bat                   
└── README.md
```

---

## Cài đặt & Chạy ứng dụng

### 1. Chuẩn bị môi trường

Cài JDK 27, Microsoft SQL Server và SQL Server Management Studio (SSMS).

### 2. Cấu hình SQL Server

1. Mở **SQL Server Configuration Manager** và bật **TCP/IP** cho SQL Server instance đang sử dụng.
2. Trong thuộc tính TCP/IP, mở **IP Addresses**, kéo xuống **IPAll**, xóa **TCP Dynamic Ports** và đặt **TCP Port** là `1433`.
3. Khởi động lại SQL Server service để áp dụng cấu hình.
4. Trong SSMS, bật chế độ xác thực **SQL Server and Windows Authentication mode** (Mixed Mode). Đảm bảo tài khoản SQL Server dùng để kết nối đã được bật.

### 3. Tạo database và phân quyền

Trong SSMS, kết nối bằng tài khoản có quyền quản trị và chạy lần lượt hai file ở thư mục gốc dự án:

1. `03_createsql.sql` — tạo database `QuanLyPhongKham` và dữ liệu mẫu.
2. `04_security.sql` — tạo tài khoản SQL, role và các cấu hình bảo mật cần thiết.

### 4. Cấu hình kết nối

Mở `db.properties` và cập nhật thông tin SQL Server:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=QuanLyPhongKham;encrypt=true;trustServerCertificate=true
db.user=sa
db.password=MAT_KHAU_SQL_SERVER
demo.password=MAT_KHAU_TAI_KHOAN_SQL_MAU
```

- Cập nhật máy chủ/cổng trong `db.url` nếu không dùng cấu hình local mặc định.
- `db.user` và `db.password` là tài khoản SQL Server ứng dụng dùng để kết nối database.
- `demo.password` phải khớp với mật khẩu các tài khoản SQL mẫu được tạo trong `04_security.sql`.

### 5. Biên dịch và chạy

Chạy file `run.bat`
Đăng nhập bằng một trong các tài khoản mẫu:

| Tài khoản đăng nhập | Họ tên | Vai trò | Mật khẩu |
|---|---|---|---|
| `hung.nv` | Nguyễn Văn Hùng | Bác sĩ | `123456` |
| `mai.tt` | Trần Thị Mai | Bác sĩ | `123456` |
| `bao.lq` | Lê Quốc Bảo | Bác sĩ | `123456` |
| `ha.pt` | Phạm Thu Hà | Bác sĩ | `123456` |
| `tuan.vm` | Vũ Minh Tuấn | Bác sĩ | `123456` |
| `lan.dt` | Đỗ Thị Lan | Bác sĩ | `123456` |
| `tung.nt` | Ngô Thanh Tùng | Lễ tân | `123456` |
| `hong.bt` | Bùi Thị Hồng | Lễ tân | `123456` |
| `son.dv` | Đặng Văn Sơn | Lễ tân | `123456` |
| `yen.ht` | Hoàng Thị Yến | Kế toán | `123456` |
| `lam.tv` | Trịnh Văn Lâm | Kế toán | `123456` |
| `ngoc.lt` | Lý Thị Ngọc | Quản trị | `123456` |

`04_security.sql` cũng tạo các tài khoản SQL Server dùng nội bộ để phân quyền truy cập database: `letan01`, `bacsi01`–`bacsi06` và `ketoan01`. Mật khẩu của các tài khoản này phải khớp với giá trị `demo.password` trong `db.properties`; đây không phải tên đăng nhập trên màn hình ứng dụng.
