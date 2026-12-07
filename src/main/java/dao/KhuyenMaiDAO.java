package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.KhuyenMai;
import util.DBConnection;

public class KhuyenMaiDAO {

    public List<KhuyenMai> getAll() {
        List<KhuyenMai> list = new ArrayList<>();
        String sql = "SELECT * FROM KhuyenMai ORDER BY MaKM";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KhuyenMai(
                    rs.getString("MaKM"), rs.getNString("TenKM"),
                    rs.getInt("PhanTramGiam"), rs.getDate("NgayBatDau"),
                    rs.getDate("NgayKetThuc"), rs.getBoolean("TrangThai")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Lấy danh sách khuyến mãi đang kích hoạt và còn trong thời gian hiệu lực
     */
    public List<KhuyenMai> getActivePromotions() {
        List<KhuyenMai> list = new ArrayList<>();
        String sql = "SELECT * FROM KhuyenMai WHERE TrangThai = 1 AND CAST(GETDATE() AS DATE) BETWEEN NgayBatDau AND NgayKetThuc ORDER BY PhanTramGiam";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new KhuyenMai(
                    rs.getString("MaKM"), rs.getNString("TenKM"),
                    rs.getInt("PhanTramGiam"), rs.getDate("NgayBatDau"),
                    rs.getDate("NgayKetThuc"), rs.getBoolean("TrangThai")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaKM FROM KhuyenMai ORDER BY MaKM DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaKM").substring(2)) + 1;
                return String.format("KM%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "KM001";
    }

    public boolean insert(KhuyenMai km) {
        String sql = "INSERT INTO KhuyenMai (MaKM, TenKM, PhanTramGiam, NgayBatDau, NgayKetThuc, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, km.getTenKM());
            ps.setInt(3, km.getPhanTramGiam());
            ps.setDate(4, km.getNgayBatDau());
            ps.setDate(5, km.getNgayKetThuc());
            ps.setBoolean(6, km.isTrangThai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(KhuyenMai km) {
        String sql = "UPDATE KhuyenMai SET TenKM=?, PhanTramGiam=?, NgayBatDau=?, NgayKetThuc=?, TrangThai=? WHERE MaKM=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, km.getTenKM());
            ps.setInt(2, km.getPhanTramGiam());
            ps.setDate(3, km.getNgayBatDau());
            ps.setDate(4, km.getNgayKetThuc());
            ps.setBoolean(5, km.isTrangThai());
            ps.setString(6, km.getMaKM());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}