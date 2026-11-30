package vn.phongkham;

public class PhieuKham {

    public int maPhieuKham;
    public int maBN;
    public String ngayKham;
    public String tenBenhNhan;
    public String tenBacSi;
    public String trieuChung;
    public String chanDoan;
    public String ketLuan;
    public String tienSuBenh;
    public String diUng;
    public int soDichVu;

    @Override
    public String toString() {
        return "PK" + maPhieuKham + " - " + tenBenhNhan + " (" + ngayKham + ")";
    }
}