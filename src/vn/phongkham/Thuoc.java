package vn.phongkham;

public class Thuoc {

    public int maThuoc;
    public String tenThuoc;
    public String donViTinh;
    public double donGia;
    public int soLuongTon;

    @Override
    public String toString() {
        return tenThuoc + " - " + String.format("%,.0f", donGia) + " đ";
    }
}
