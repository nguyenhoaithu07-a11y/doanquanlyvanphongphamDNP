package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.NhaCungCap;
import util.DBConnection;

public class NhaCungCapDAO {

    public List<NhaCungCap> getAll() {
        List<NhaCungCap> list = new ArrayList<>();
        String sql = "SELECT * FROM NhaCungCap ORDER BY MaNCC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new NhaCungCap(
                    rs.getString("MaNCC"), rs.getNString("TenNCC"),
                    rs.getString("SoDienThoai"), rs.getNString("DiaChi"), rs.getString("Email")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}