package vn.phongkham;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class MatKhau {

    private MatKhau() {
    }

    public static String bam(String matKhau) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(matKhau.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) {
                sb.append(String.format("%02X", x));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Không băm được mật khẩu", e);
        }
    }

    public static String bamCoSalt(String salt, String matKhau) {
        return bam(salt + matKhau);
    }
}
