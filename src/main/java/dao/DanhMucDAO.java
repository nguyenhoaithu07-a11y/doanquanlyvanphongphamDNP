package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.DanhMuc;
import util.DBConnection;

public class DanhMucDAO {

    public List<DanhMuc> getAll() {
        List<DanhMuc> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhMuc ORDER BY MaDM";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new DanhMuc(rs.getString("MaDM"), rs.getNString("TenDM")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaDM FROM DanhMuc ORDER BY MaDM DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaDM").substring(2)) + 1;
                return String.format("DM%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "DM001";
    }

    public boolean insert(String tenDM) {
        String sql = "INSERT INTO DanhMuc (MaDM, TenDM) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, tenDM);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(DanhMuc dm) {
        String sql = "UPDATE DanhMuc SET TenDM = ? WHERE MaDM = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, dm.getTenDM());
            ps.setString(2, dm.getMaDM());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    /**
     * Kiểm tra danh mục có đang được sản phẩm nào sử dụng không
     */
    public boolean isInUse(String maDM) {
        String sql = "SELECT COUNT(*) FROM VanPhongPham WHERE MaDM = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDM);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }

    public boolean delete(String maDM) {
        String sql = "DELETE FROM DanhMuc WHERE MaDM = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maDM);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}