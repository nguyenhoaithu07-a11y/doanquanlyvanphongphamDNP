package model;

public class ChiTietPhieuNhap {
    private String maPN, maVPP, tenVPP, donViTinh;
    private int soLuong;
    private double donGiaNhap, thanhTien;

    public ChiTietPhieuNhap() {}

    public ChiTietPhieuNhap(String maPN, String maVPP, String tenVPP, String donViTinh, int soLuong, double donGiaNhap) {
        this.maPN = maPN;
        this.maVPP = maVPP;
        this.tenVPP = tenVPP;
        this.donViTinh = donViTinh;
        this.soLuong = soLuong;
        this.donGiaNhap = donGiaNhap;
        this.thanhTien = soLuong * donGiaNhap;
    }

    public String getMaPN() { return maPN; }
    public void setMaPN(String maPN) { this.maPN = maPN; }
    public String getMaVPP() { return maVPP; }
    public void setMaVPP(String maVPP) { this.maVPP = maVPP; }
    public String getTenVPP() { return tenVPP; }
    public void setTenVPP(String tenVPP) { this.tenVPP = tenVPP; }
    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
        this.thanhTien = this.soLuong * this.donGiaNhap;
    }
    public double getDonGiaNhap() { return donGiaNhap; }
    public void setDonGiaNhap(double donGiaNhap) {
        this.donGiaNhap = donGiaNhap;
        this.thanhTien = this.soLuong * this.donGiaNhap;
    }
    public double getThanhTien() { return thanhTien; }
    public void setThanhTien(double thanhTien) { this.thanhTien = thanhTien; }
}