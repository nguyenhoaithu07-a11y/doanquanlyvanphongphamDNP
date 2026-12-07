package model;

public class ChiTietHoaDon {
    private String maHD, maVPP, tenVPP, donViTinh;
    private int soLuong;
    private double donGia, thanhTien;

    public ChiTietHoaDon() {}

    public ChiTietHoaDon(String maHD, String maVPP, String tenVPP, String donViTinh, int soLuong, double donGia) {
        this.maHD = maHD;
        this.maVPP = maVPP;
        this.tenVPP = tenVPP;
        this.donViTinh = donViTinh;
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.thanhTien = soLuong * donGia;
    }

    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }
    public String getMaVPP() { return maVPP; }
    public void setMaVPP(String maVPP) { this.maVPP = maVPP; }
    public String getTenVPP() { return tenVPP; }
    public void setTenVPP(String tenVPP) { this.tenVPP = tenVPP; }
    public String getDonViTinh() { return donViTinh; }
    public void setDonViTinh(String donViTinh) { this.donViTinh = donViTinh; }
    public int getSoLuong() { return soLuong; }
    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
        this.thanhTien = this.soLuong * this.donGia;
    }
    public double getDonGia() { return donGia; }
    public void setDonGia(double donGia) {
        this.donGia = donGia;
        this.thanhTien = this.soLuong * this.donGia;
    }
    public double getThanhTien() { return thanhTien; }
    public void setThanhTien(double thanhTien) { this.thanhTien = thanhTien; }
}