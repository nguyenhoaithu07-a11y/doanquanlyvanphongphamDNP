package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

public class ThongKeDAO {

    /**
     * Thống kê doanh thu, tiền vốn và lợi nhuận theo NGAY / THANG / NAM
     */
    public List<Object[]> getDoanhThuLoiNhuan(String loai) {
        List<Object[]> list = new ArrayList<>();
        String groupExpr;
        if ("THANG".equals(loai)) {
            groupExpr = "FORMAT(hd.NgayLap, 'MM/yyyy')";
        } else if ("NAM".equals(loai)) {
            groupExpr = "CAST(YEAR(hd.NgayLap) AS VARCHAR(10))";
        } else {
            groupExpr = "FORMAT(hd.NgayLap, 'dd/MM/yyyy')";
        }

        String sql = "SELECT " + groupExpr + " AS ThoiGian, "
                   + "COUNT(DISTINCT hd.MaHD) AS SoHD, "
                   + "SUM(ct.ThanhTien) - ISNULL(SUM(DISTINCT hd.GiamGia), 0) AS DoanhThu, "
                   + "SUM(ct.SoLuong * v.GiaNhap) AS TienVon "
                   + "FROM HoaDon hd "
                   + "JOIN ChiTietHoaDon ct ON hd.MaHD = ct.MaHD "
                   + "JOIN VanPhongPham v ON ct.MaVPP = v.MaVPP "
                   + "GROUP BY " + groupExpr + " ORDER BY MIN(hd.NgayLap) DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                double doanhThu = rs.getDouble("DoanhThu");
                double tienVon = rs.getDouble("TienVon");
                list.add(new Object[]{
                    rs.getString("ThoiGian"),
                    rs.getInt("SoHD"),
                    doanhThu,
                    tienVon,
                    doanhThu - tienVon
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> getTopBanChay() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT TOP 10 v.MaVPP, v.TenVPP, dm.TenDM, SUM(ct.SoLuong) AS DaBan, SUM(ct.ThanhTien) AS DoanhThu "
                   + "FROM ChiTietHoaDon ct "
                   + "JOIN VanPhongPham v ON ct.MaVPP = v.MaVPP "
                   + "JOIN DanhMuc dm ON v.MaDM = dm.MaDM "
                   + "GROUP BY v.MaVPP, v.TenVPP, dm.TenDM ORDER BY DaBan DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaVPP"), rs.getNString("TenVPP"), rs.getNString("TenDM"),
                    rs.getInt("DaBan"), rs.getDouble("DoanhThu")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> getThongKeTheoDanhMuc() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT dm.MaDM, dm.TenDM, COUNT(DISTINCT v.MaVPP) AS SoMatHang, "
                   + "ISNULL(SUM(ct.SoLuong), 0) AS TongBan, ISNULL(SUM(ct.ThanhTien), 0) AS DoanhThu "
                   + "FROM DanhMuc dm "
                   + "LEFT JOIN VanPhongPham v ON dm.MaDM = v.MaDM "
                   + "LEFT JOIN ChiTietHoaDon ct ON v.MaVPP = ct.MaVPP "
                   + "GROUP BY dm.MaDM, dm.TenDM ORDER BY DoanhThu DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaDM"), rs.getNString("TenDM"),
                    rs.getInt("SoMatHang"), rs.getInt("TongBan"), rs.getDouble("DoanhThu")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}