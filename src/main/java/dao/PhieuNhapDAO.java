package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ChiTietPhieuNhap;
import model.PhieuNhap;
import util.DBConnection;

public class PhieuNhapDAO {

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaPN FROM PhieuNhap ORDER BY MaPN DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaPN").substring(2)) + 1;
                return String.format("PN%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "PN001";
    }

    /**
     * Lập phiếu nhập hàng: Thêm PhieuNhap, ChiTietPhieuNhap, cộng tồn kho và cập nhật giá nhập
     */
    public String taoPhieuNhap(PhieuNhap pn, List<ChiTietPhieuNhap> chiTietList) throws SQLException {
        String maPN = generateNewId();
        String sqlPN = "INSERT INTO PhieuNhap (MaPN, NgayNhap, MaNCC, MaNV, TongTien) VALUES (?, GETDATE(), ?, ?, ?)";
        String sqlCT = "INSERT INTO ChiTietPhieuNhap (MaPN, MaVPP, SoLuong, DonGiaNhap) VALUES (?, ?, ?, ?)";
        String sqlVPP = "UPDATE VanPhongPham SET SoLuongTon = SoLuongTon + ?, GiaNhap = ? WHERE MaVPP = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psPN = conn.prepareStatement(sqlPN)) {
                psPN.setString(1, maPN);
                psPN.setString(2, pn.getMaNCC());
                psPN.setString(3, pn.getMaNV());
                psPN.setDouble(4, pn.getTongTien());
                psPN.executeUpdate();
            }

            try (PreparedStatement psCT = conn.prepareStatement(sqlCT);
                 PreparedStatement psVPP = conn.prepareStatement(sqlVPP)) {
                for (ChiTietPhieuNhap ct : chiTietList) {
                    psCT.setString(1, maPN);
                    psCT.setString(2, ct.getMaVPP());
                    psCT.setInt(3, ct.getSoLuong());
                    psCT.setDouble(4, ct.getDonGiaNhap());
                    psCT.executeUpdate();

                    psVPP.setInt(1, ct.getSoLuong());
                    psVPP.setDouble(2, ct.getDonGiaNhap());
                    psVPP.setString(3, ct.getMaVPP());
                    psVPP.executeUpdate();
                }
            }

            conn.commit();
            return maPN;
        } catch (SQLException ex) {
            if (conn != null) conn.rollback();
            throw ex;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<PhieuNhap> getAll() {
        List<PhieuNhap> list = new ArrayList<>();
        String sql = "SELECT pn.*, ncc.TenNCC, nv.HoTen AS TenNV FROM PhieuNhap pn "
                   + "JOIN NhaCungCap ncc ON pn.MaNCC = ncc.MaNCC "
                   + "JOIN NhanVien nv ON pn.MaNV = nv.MaNV ORDER BY pn.NgayNhap DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PhieuNhap pn = new PhieuNhap();
                pn.setMaPN(rs.getString("MaPN"));
                pn.setNgayNhap(rs.getTimestamp("NgayNhap"));
                pn.setMaNCC(rs.getString("MaNCC"));
                pn.setTenNCC(rs.getNString("TenNCC"));
                pn.setMaNV(rs.getString("MaNV"));
                pn.setTenNV(rs.getNString("TenNV"));
                pn.setTongTien(rs.getDouble("TongTien"));
                list.add(pn);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}