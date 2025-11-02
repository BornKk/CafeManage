package DAL;

import DTO.SupplierDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class SupplierDAL {
    private static final Logger logger = Logger.getLogger(SupplierDAL.class.getName());

    public List<SupplierDTO> getAll() {
        List<SupplierDTO> list = new ArrayList<>();
        String sql = "SELECT Id, Name, Phone, Address, IsActive FROM dbo.Suppliers ORDER BY Name";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SupplierDTO s = new SupplierDTO();
                s.setId(String.valueOf(rs.getLong("Id")));
                s.setName(rs.getString("Name"));
                s.setPhone(rs.getString("Phone"));
                s.setAddress(rs.getString("Address"));
                s.setIsActive(rs.getBoolean("IsActive"));
                list.add(s);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "getAll", e);
        }
        return list;
    }

    public int insert(String name, String phone, String address, boolean active) throws SQLException {
        String sql = "INSERT INTO dbo.Suppliers(Name,Phone,Address,IsActive) VALUES(?,?,?,?)";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, phone == null ? null : phone.trim());
            ps.setString(3, address == null ? null : address.trim());
            ps.setBoolean(4, active);
            return ps.executeUpdate();
        }
    }

    public int update(long id, String name, String phone, String address, boolean active) throws SQLException {
        String sql = "UPDATE dbo.Suppliers SET Name=?, Phone=?, Address=?, IsActive=? WHERE Id=?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, phone == null ? null : phone.trim());
            ps.setString(3, address == null ? null : address.trim());
            ps.setBoolean(4, active);
            ps.setLong(5, id);
            return ps.executeUpdate();
        }
    }

    public int delete(long id) throws SQLException {
        String sql = "DELETE FROM dbo.Suppliers WHERE Id=?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }
}
