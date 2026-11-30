package vn.phongkham;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Database {

    private static final Properties CAU_HINH = new Properties();

    private static String phienTaiKhoan = null;
    private static String phienMatKhau = null;

    static {
        try (InputStream in = new FileInputStream("db.properties")) {
            CAU_HINH.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.out.println("[CẢNH BÁO] Không đọc được db.properties, dùng cấu hình mặc định.");
            CAU_HINH.setProperty("db.url",
                "jdbc:sqlserver://localhost:1433;databaseName=QuanLyPhongKham;encrypt=true;trustServerCertificate=true");
            CAU_HINH.setProperty("db.user", "sa");
            CAU_HINH.setProperty("db.password", "");
        }
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.out.println("[LỖI] Không tìm thấy driver mssql-jdbc trong thư mục lib.");
        }
    }

    private Database() {
    }

    public static void datPhien(String taiKhoan, String matKhau) {
        phienTaiKhoan = taiKhoan;
        phienMatKhau = matKhau;
    }

    public static void dangXuat() {
        phienTaiKhoan = null;
        phienMatKhau = null;
    }

    public static boolean laQuanTri() {
        return phienTaiKhoan == null;
    }

    public static String taiKhoanHienTai() {
        return phienTaiKhoan == null ? CAU_HINH.getProperty("db.user") : phienTaiKhoan;
    }

    public static Connection ketNoi() throws SQLException {
        if (phienTaiKhoan != null) {
            return DriverManager.getConnection(CAU_HINH.getProperty("db.url"), phienTaiKhoan, phienMatKhau);
        }
        return ketNoiQuanTri();
    }

    public static Connection ketNoiQuanTri() throws SQLException {
        return DriverManager.getConnection(CAU_HINH.getProperty("db.url"),
                CAU_HINH.getProperty("db.user"), CAU_HINH.getProperty("db.password"));
    }

    public static Connection ketNoi(String tenDangNhap, String matKhau) throws SQLException {
        return DriverManager.getConnection(CAU_HINH.getProperty("db.url"), tenDangNhap, matKhau);
    }

    public static String matKhauDemo() {
        String p = CAU_HINH.getProperty("demo.password");
        return (p == null || p.trim().isEmpty()) ? "Nhom30@AHTX" : p.trim();
    }

    public static void main(String[] args) {
        try (Connection c = ketNoi()) {
            System.out.println("Kết nối thành công tới database: " + c.getCatalog());
        } catch (SQLException e) {
            System.out.println("Kết nối thất bại: " + e.getMessage());
        }
    }
}
