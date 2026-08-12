package model;

public class CauThu {
    private int maCauThu;
    private String tenCauThu;
    private String viTri; // Gôn, Thòng, Cánh, Cắm
    private double diemGoc;
    private double phongDo;
    private boolean thamGiaTuanNay; // Trong SQL là BIT, trong Java dùng boolean

    public CauThu() {}

    public CauThu(int maCauThu, String tenCauThu, String viTri, double diemGoc, double phongDo, boolean thamGiaTuanNay) {
        this.maCauThu = maCauThu;
        this.tenCauThu = tenCauThu;
        this.viTri = viTri;
        this.diemGoc = diemGoc;
        this.phongDo = phongDo;
        this.thamGiaTuanNay = thamGiaTuanNay;
    }

    // ==========================================
    // HÀM ĐẶC BIỆT: TỰ ĐỘNG TÍNH ĐIỂM TỔNG (OVR)
    // ==========================================
    public double getOVR() {
        // Thuật toán: Điểm tổng = Điểm gốc + Phong độ hiện tại
        return this.diemGoc + this.phongDo;
    }

    // --- Các hàm Get/Set cơ bản ---
    public int getMaCauThu() { return maCauThu; }
    public void setMaCauThu(int maCauThu) { this.maCauThu = maCauThu; }

    public String getTenCauThu() { return tenCauThu; }
    public void setTenCauThu(String tenCauThu) { this.tenCauThu = tenCauThu; }

    public String getViTri() { return viTri; }
    public void setViTri(String viTri) { this.viTri = viTri; }

    public double getDiemGoc() { return diemGoc; }
    public void setDiemGoc(double diemGoc) { this.diemGoc = diemGoc; }

    public double getPhongDo() { return phongDo; }
    public void setPhongDo(double phongDo) { this.phongDo = phongDo; }

    public boolean isThamGiaTuanNay() { return thamGiaTuanNay; }
    public void setThamGiaTuanNay(boolean thamGiaTuanNay) { this.thamGiaTuanNay = thamGiaTuanNay; }

    // Hàm toString giúp debug dễ hơn
    @Override
    public String toString() {
        return tenCauThu + " (" + viTri + ") - OVR: " + getOVR();
    }
}