package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.NhanVien;
import util.DBConnection;

public class NhanVienDAO {

    public List<NhanVien> getAll() {
        List<NhanVien> list = new ArrayList<>();
        String sql = "SELECT * FROM NhanVien ORDER BY MaNV";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new NhanVien(
                    rs.getString("MaNV"),
                    rs.getNString("HoTen"),
                    rs.getNString("GioiTinh"),
                    rs.getDate("NgaySinh"),
                    rs.getString("SoDienThoai"),
                    rs.getNString("DiaChi"),
                    rs.getNString("ChucVu")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaNV FROM NhanVien ORDER BY MaNV DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaNV").substring(2)) + 1;
                return String.format("NV%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "NV001";
    }

    public boolean insert(NhanVien nv) {
        String sql = "INSERT INTO NhanVien (MaNV, HoTen, GioiTinh, NgaySinh, SoDienThoai, DiaChi, ChucVu) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, generateNewId());
            ps.setNString(2, nv.getHoTen());
            ps.setNString(3, nv.getGioiTinh());
            ps.setDate(4, nv.getNgaySinh());
            ps.setString(5, nv.getSoDienThoai());
            ps.setNString(6, nv.getDiaChi());
            ps.setNString(7, nv.getChucVu());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(NhanVien nv) {
        String sql = "UPDATE NhanVien SET HoTen=?, GioiTinh=?, NgaySinh=?, SoDienThoai=?, DiaChi=?, ChucVu=? WHERE MaNV=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, nv.getHoTen());
            ps.setNString(2, nv.getGioiTinh());
            ps.setDate(3, nv.getNgaySinh());
            ps.setString(4, nv.getSoDienThoai());
            ps.setNString(5, nv.getDiaChi());
            ps.setNString(6, nv.getChucVu());
            ps.setString(7, nv.getMaNV());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean delete(String maNV) {
        String sql = "DELETE FROM NhanVien WHERE MaNV = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maNV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}