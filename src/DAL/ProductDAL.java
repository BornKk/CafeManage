package DAL;

import DTO.CategoryDTO;
import DTO.ProductDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ProductDAL {
    private static final Logger logger = Logger.getLogger(ProductDAL.class.getName());

    /** Lấy TẤT CẢ product theo Category (không lọc IsActive) */
    public List<ProductDTO> getProductsByCategory(CategoryDTO cat) {
        List<ProductDTO> list = new ArrayList<>();
        String sql = "SELECT Id, Code, Name, UnitPrice, IsActive " +
                     "FROM dbo.Products WHERE CategoryId = ? ORDER BY Code";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, Long.parseLong(cat.getId()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductDTO p = new ProductDTO();
                    p.setId(String.valueOf(rs.getLong("Id")));
                    p.setCode(rs.getString("Code"));
                    p.setName(rs.getString("Name"));
                    p.setUnitPrice(rs.getDouble("UnitPrice"));
                    p.setIsActive(rs.getBoolean("IsActive"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "getProductsByCategory", e);
        }
        return list;
    }

    /** Giữ nguyên các hàm bên dưới */
    public boolean existsCode(String code) {
        String sql = "SELECT 1 FROM dbo.Products WHERE Code = ?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "existsCode", e);
            return false;
        }
    }

    public boolean existsCodeExceptId(String code, String excludeId) {
        String sql = "SELECT 1 FROM dbo.Products WHERE Code = ? AND Id <> ?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            ps.setLong(2, Long.parseLong(excludeId));
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "existsCodeExceptId", e);
            return false;
        }
    }

    public int insert(long categoryId, String code, String name, double price, boolean active) throws SQLException {
        String sql = "INSERT INTO dbo.Products(CategoryId,Code,Name,UnitPrice,IsActive) VALUES(?,?,?,?,?)";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            ps.setString(2, code.trim());
            ps.setString(3, name.trim());
            ps.setDouble(4, price);
            ps.setBoolean(5, active);
            return ps.executeUpdate();
        }
    }

    public int update(long id, long categoryId, String code, String name, double price, boolean active) throws SQLException {
        String sql = "UPDATE dbo.Products SET CategoryId=?, Code=?, Name=?, UnitPrice=?, IsActive=? WHERE Id=?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, categoryId);
            ps.setString(2, code.trim());
            ps.setString(3, name.trim());
            ps.setDouble(4, price);
            ps.setBoolean(5, active);
            ps.setLong(6, id);
            return ps.executeUpdate();
        }
    }

    public int delete(long id) throws SQLException {
        String sql = "DELETE FROM dbo.Products WHERE Id=?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }
}
