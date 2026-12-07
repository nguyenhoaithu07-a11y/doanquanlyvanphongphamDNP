package model;

public class VanPhongPham {
    private String maVPP, tenVPP, maDM, tenDM, maTH, tenTH, donViTinh, moTa;
    private double giaNhap, giaBan;
    private int soLuongTon, mucCanhBao;
    private boolean trangThai;

    public VanPhongPham() {}

    public String getMaVPP() { return maVPP; }
    public void setMaVPP(String maVPP) { this.maVPP = maVPP; }
    public String getTenVPP() { return tenVPP; }
    public void setTenVPP(String tenVPP) { this.tenVPP = tenVPP; }
    public String getMaDM() { return maDM; }
    public void setMaDM(String maDM) { this.maDM = maDM; }
    public String getTenDM() { return tenDM; }
    public void setTenDM(String tenDM) { this.tenDM = tenDM; }
    public String getMaTH() { return maTH; }
    public void setMaTH(String maTH) { this.maTH = maTH; }
    public String getTenTH() { return tenTH; }
    public void setTenTH(String tenTH) { this.tenTH = tenTH; }
    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }
    public double getGiaNhap() { return giaNhap; }
    public void setGiaNhap(double giaNhap) { this.giaNhap = giaNhap; }
    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }
    public int getSoLuongTon() { return soLuongTon; }
    public void setSoLuongTon(int soLuongTon) { this.soLuongTon = soLuongTon; }
    public int getMucCanhBao() { return mucCanhBao; }
    public void setMucCanhBao(int mucCanhBao) { this.mucCanhBao = mucCanhBao; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public boolean isTrangThai() { return trangThai; }
    public void setTrangThai(boolean trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() { return maVPP + " - " + tenVPP + " (" + donViTinh + ")"; }
}