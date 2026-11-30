package vn.phongkham;

public class DichVu {

    public int maDichVu;
    public String tenDichVu;
    public double donGia;

    @Override
    public String toString() {
        return tenDichVu + " - " + String.format("%,.0f", donGia) + " đ";
    }
}
