package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.VanPhongPham;
import util.DBConnection;

public class VanPhongPhamDAO {

    private VanPhongPham mapRow(ResultSet rs) throws SQLException {
        VanPhongPham v = new VanPhongPham();
        v.setMaVPP(rs.getString("MaVPP"));
        v.setTenVPP(rs.getNString("TenVPP"));
        v.setMaDM(rs.getString("MaDM"));
        v.setTenDM(rs.getNString("TenDM"));
        v.setMaTH(rs.getString("MaTH"));
        v.setTenTH(rs.getNString("TenTH"));
        v.setDonViTinh(rs.getNString("DonViTinh"));
        v.setGiaNhap(rs.getDouble("GiaNhap"));
        v.setGiaBan(rs.getDouble("GiaBan"));
        v.setSoLuongTon(rs.getInt("SoLuongTon"));
        v.setMucCanhBao(rs.getInt("MucCanhBao"));
        v.setMoTa(rs.getNString("MoTa"));
        v.setTrangThai(rs.getBoolean("TrangThai"));
        return v;
    }

    public List<VanPhongPham> getAll() {
        List<VanPhongPham> list = new ArrayList<>();
        String sql = "SELECT v.*, dm.TenDM, th.TenTH FROM VanPhongPham v "
                   + "JOIN DanhMuc dm ON v.MaDM = dm.MaDM "
                   + "JOIN ThuongHieu th ON v.MaTH = th.MaTH "
                   + "WHERE v.TrangThai = 1 ORDER BY v.MaVPP";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<VanPhongPham> search(String keyword, String maDM, String maTH) {
        List<VanPhongPham> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT v.*, dm.TenDM, th.TenTH FROM VanPhongPham v "
          + "JOIN DanhMuc dm ON v.MaDM = dm.MaDM "
          + "JOIN ThuongHieu th ON v.MaTH = th.MaTH "
          + "WHERE v.TrangThai = 1 AND (v.TenVPP LIKE ? OR v.MaVPP LIKE ?)"
        );
        if (maDM != null && !maDM.isEmpty()) sql.append(" AND v.MaDM = ?");
        if (maTH != null && !maTH.isEmpty()) sql.append(" AND v.MaTH = ?");
        sql.append(" ORDER BY v.MaVPP");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setNString(idx++, "%" + keyword + "%");
            ps.setString(idx++, "%" + keyword + "%");
            if (maDM != null && !maDM.isEmpty()) ps.setString(idx++, maDM);
            if (maTH != null && !maTH.isEmpty()) ps.setString(idx++, maTH);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean existsId(String maVPP) {
        String sql = "SELECT 1 FROM VanPhongPham WHERE MaVPP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maVPP);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) { return false; }
    }

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaVPP FROM VanPhongPham ORDER BY MaVPP DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaVPP").substring(3)) + 1;
                return String.format("VPP%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "VPP001";
    }

    public boolean insert(VanPhongPham v) {
        String sql = "INSERT INTO VanPhongPham (MaVPP, TenVPP, MaDM, MaTH, DonViTinh, GiaNhap, GiaBan, SoLuongTon, MucCanhBao, MoTa, TrangThai) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getMaVPP());
            ps.setNString(2, v.getTenVPP());
            ps.setString(3, v.getMaDM());
            ps.setString(4, v.getMaTH());
            ps.setNString(5, v.getDonViTinh());
            ps.setDouble(6, v.getGiaNhap());
            ps.setDouble(7, v.getGiaBan());
            ps.setInt(8, v.getSoLuongTon());
            ps.setInt(9, v.getMucCanhBao());
            ps.setNString(10, v.getMoTa());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean update(VanPhongPham v) {
        String sql = "UPDATE VanPhongPham SET TenVPP=?, MaDM=?, MaTH=?, DonViTinh=?, GiaNhap=?, GiaBan=?, SoLuongTon=?, MucCanhBao=?, MoTa=? WHERE MaVPP=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, v.getTenVPP());
            ps.setString(2, v.getMaDM());
            ps.setString(3, v.getMaTH());
            ps.setNString(4, v.getDonViTinh());
            ps.setDouble(5, v.getGiaNhap());
            ps.setDouble(6, v.getGiaBan());
            ps.setInt(7, v.getSoLuongTon());
            ps.setInt(8, v.getMucCanhBao());
            ps.setNString(9, v.getMoTa());
            ps.setString(10, v.getMaVPP());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    /**
     * Ngừng kinh doanh (xóa mềm để bảo toàn hóa đơn lịch sử)
     */
    public boolean stopSelling(String maVPP) {
        String sql = "UPDATE VanPhongPham SET TrangThai = 0 WHERE MaVPP = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maVPP);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}