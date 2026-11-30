package vn.phongkham;

public class LichHen {

    public int maLichHen;
    public int maBN;
    public int maNV;
    public String ngayHen;
    public String gioHen;
    public String tenBenhNhan;
    public String tenBacSi;
    public String lyDo;
    public String trangThai;

    @Override
    public String toString() {
        return "LH" + maLichHen + " - " + tenBenhNhan + " (" + ngayHen + " " + gioHen + ")";
    }
}
