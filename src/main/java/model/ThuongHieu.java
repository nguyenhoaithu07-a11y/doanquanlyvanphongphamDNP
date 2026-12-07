package model;

public class ThuongHieu {
    private String maTH, tenTH, quocGia;

    public ThuongHieu() {}
    public ThuongHieu(String maTH, String tenTH, String quocGia) {
        this.maTH = maTH;
        this.tenTH = tenTH;
        this.quocGia = quocGia;
    }

    public String getMaTH() { return maTH; }
    public void setMaTH(String maTH) { this.maTH = maTH; }
    public String getTenTH() { return tenTH; }
    public void setTenTH(String tenTH) { this.tenTH = tenTH; }
    public String getQuocGia() { return quocGia; }
    public void setQuocGia(String quocGia) { this.quocGia = quocGia; }

    @Override
    public String toString() { return tenTH; }
}