package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ThuongHieu;
import util.DBConnection;

public class ThuongHieuDAO {

    public List<ThuongHieu> getAll() {
        List<ThuongHieu> list = new ArrayList<>();
        String sql = "SELECT * FROM ThuongHieu ORDER BY MaTH";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new ThuongHieu(rs.getString("MaTH"), rs.getNString("TenTH"), rs.getNString("QuocGia")));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaTH FROM ThuongHieu ORDER BY MaTH DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaTH").substring(2)) + 1;
                return String.format("TH%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "TH001";
    }

    public boolean insert(String tenTH, String quocGia) {
        String sql = "INSERT INTO ThuongHieu (MaTH, TenTH, QuocGia) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, tenTH);
            ps.setNString(3, quocGia);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(ThuongHieu th) {
        String sql = "UPDATE ThuongHieu SET TenTH = ?, QuocGia = ? WHERE MaTH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, th.getTenTH());
            ps.setNString(2, th.getQuocGia());
            ps.setString(3, th.getMaTH());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean isInUse(String maTH) {
        String sql = "SELECT COUNT(*) FROM VanPhongPham WHERE MaTH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTH);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return true;
    }

    public boolean delete(String maTH) {
        String sql = "DELETE FROM ThuongHieu WHERE MaTH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maTH);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}