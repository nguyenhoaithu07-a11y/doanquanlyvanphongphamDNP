package model;

public class KhachHang {
    private String maKH, hoTen, soDienThoai, email, diaChi, loaiKhach;

    public KhachHang() {}

    public KhachHang(String maKH, String hoTen, String soDienThoai, String email, String diaChi, String loaiKhach) {
        this.maKH = maKH;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.diaChi = diaChi;
        this.loaiKhach = loaiKhach;
    }

    public String getMaKH() { return maKH; }
    public void setMaKH(String maKH) { this.maKH = maKH; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }
    public String getLoaiKhach() { return loaiKhach; }
    public void setLoaiKhach(String loaiKhach) { this.loaiKhach = loaiKhach; }

    public String getTenLoaiKhach() {
        return "su_dung_thuong_xuyen".equalsIgnoreCase(loaiKhach) ? "Thường xuyên (Đơn vị/Cty)" : "Khách lẻ";
    }

    @Override
    public String toString() {
        return hoTen + " (" + soDienThoai + ") - " + getTenLoaiKhach();
    }
}