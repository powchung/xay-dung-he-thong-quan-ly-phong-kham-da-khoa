package vn.phongkham;

public class NguoiDung {

    public final int maNV;
    public final String hoTen;
    public final String tenDangNhap;
    public final int maVaiTro;
    public final String tenVaiTro;

    public NguoiDung(int maNV, String hoTen, String tenDangNhap, int maVaiTro, String tenVaiTro) {
        this.maNV = maNV;
        this.hoTen = hoTen;
        this.tenDangNhap = tenDangNhap;
        this.maVaiTro = maVaiTro;
        this.tenVaiTro = tenVaiTro;
    }

    public boolean laBacSi() {
        return maVaiTro == 1;
    }

    public boolean laLeTan() {
        return maVaiTro == 2;
    }

    public boolean laKeToan() {
        return maVaiTro == 3;
    }

    public boolean laQuanTri() {
        return maVaiTro == 4;
    }
}
