package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ChiTietHoaDon;
import model.HoaDon;
import util.DBConnection;

public class HoaDonDAO {

    public String generateNewId() {
        String sql = "SELECT TOP 1 MaHD FROM HoaDon ORDER BY MaHD DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int num = Integer.parseInt(rs.getString("MaHD").substring(2)) + 1;
                return String.format("HD%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "HD001";
    }

    /**
     * Lập hóa đơn bán hàng (Transaction): Lưu HoaDon, lưu ChiTietHoaDon và trừ tồn kho
     */
    public String taoHoaDon(HoaDon hd, List<ChiTietHoaDon> chiTietList) throws SQLException {
        String maHD = generateNewId();
        String sqlHD = "INSERT INTO HoaDon (MaHD, NgayLap, MaNV, MaKH, MaKM, TongTien, GiamGia, ThanhToan, PhuongThucThanhToan) "
                     + "VALUES (?, GETDATE(), ?, ?, ?, ?, ?, ?, ?)";
        String sqlCT = "INSERT INTO ChiTietHoaDon (MaHD, MaVPP, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
        String sqlTon = "UPDATE VanPhongPham SET SoLuongTon = SoLuongTon - ? WHERE MaVPP = ? AND SoLuongTon >= ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
                psHD.setString(1, maHD);
                psHD.setString(2, hd.getMaNV());
                psHD.setString(3, hd.getMaKH());
                psHD.setString(4, hd.getMaKM());
                psHD.setDouble(5, hd.getTongTien());
                psHD.setDouble(6, hd.getGiamGia());
                psHD.setDouble(7, hd.getThanhToan());
                psHD.setNString(8, hd.getPhuongThucThanhToan());
                psHD.executeUpdate();
            }

            try (PreparedStatement psCT = conn.prepareStatement(sqlCT);
                 PreparedStatement psTon = conn.prepareStatement(sqlTon)) {
                for (ChiTietHoaDon ct : chiTietList) {
                    psTon.setInt(1, ct.getSoLuong());
                    psTon.setString(2, ct.getMaVPP());
                    psTon.setInt(3, ct.getSoLuong());
                    if (psTon.executeUpdate() == 0) {
                        throw new SQLException("Sản phẩm " + ct.getTenVPP() + " không đủ số lượng tồn kho!");
                    }

                    psCT.setString(1, maHD);
                    psCT.setString(2, ct.getMaVPP());
                    psCT.setInt(3, ct.getSoLuong());
                    psCT.setDouble(4, ct.getDonGia());
                    psCT.executeUpdate();
                }
            }

            conn.commit();
            return maHD;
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

    public List<HoaDon> getByDateRange(String tuNgay, String denNgay) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT hd.*, nv.HoTen AS TenNV, ISNULL(kh.HoTen, N'Khách lẻ') AS TenKH, ISNULL(km.TenKM, N'Không') AS TenKM "
                   + "FROM HoaDon hd "
                   + "JOIN NhanVien nv ON hd.MaNV = nv.MaNV "
                   + "LEFT JOIN KhachHang kh ON hd.MaKH = kh.MaKH "
                   + "LEFT JOIN KhuyenMai km ON hd.MaKM = km.MaKM "
                   + "WHERE CAST(hd.NgayLap AS DATE) BETWEEN ? AND ? "
                   + "ORDER BY hd.NgayLap DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tuNgay);
            ps.setString(2, denNgay);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HoaDon hd = new HoaDon();
                    hd.setMaHD(rs.getString("MaHD"));
                    hd.setNgayLap(rs.getTimestamp("NgayLap"));
                    hd.setMaNV(rs.getString("MaNV"));
                    hd.setTenNV(rs.getNString("TenNV"));
                    hd.setMaKH(rs.getString("MaKH"));
                    hd.setTenKH(rs.getNString("TenKH"));
                    hd.setTenKM(rs.getNString("TenKM"));
                    hd.setTongTien(rs.getDouble("TongTien"));
                    hd.setGiamGia(rs.getDouble("GiamGia"));
                    hd.setThanhToan(rs.getDouble("ThanhToan"));
                    hd.setPhuongThucThanhToan(rs.getNString("PhuongThucThanhToan"));
                    list.add(hd);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<ChiTietHoaDon> getChiTietByMaHD(String maHD) {
        List<ChiTietHoaDon> list = new ArrayList<>();
        String sql = "SELECT ct.*, v.TenVPP, v.DonViTinh FROM ChiTietHoaDon ct "
                   + "JOIN VanPhongPham v ON ct.MaVPP = v.MaVPP WHERE ct.MaHD = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maHD);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = new ChiTietHoaDon(
                        rs.getString("MaHD"), rs.getString("MaVPP"),
                        rs.getNString("TenVPP"), rs.getNString("DonViTinh"),
                        rs.getInt("SoLuong"), rs.getDouble("DonGia")
                    );
                    ct.setThanhTien(rs.getDouble("ThanhTien"));
                    list.add(ct);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}