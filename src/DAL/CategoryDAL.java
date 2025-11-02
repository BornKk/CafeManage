package DAL;

import DTO.CategoryDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CategoryDAL {
    private static final Logger logger = Logger.getLogger(CategoryDAL.class.getName());

    // ⬇️ HÀM NÀY PHẢI TỒN TẠI để BLL gọi được
    public List<CategoryDTO> getAllCategories() {
        List<CategoryDTO> list = new ArrayList<>();
        String sql = "SELECT Id, Code, Name, IsActive FROM dbo.Categories ORDER BY Code";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CategoryDTO dto = new CategoryDTO();
                dto.setId(String.valueOf(rs.getLong("Id")));
                dto.setCode(rs.getString("Code"));
                dto.setName(rs.getString("Name"));
                dto.setIsActive(rs.getBoolean("IsActive"));
                list.add(dto);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "getAllCategories", e);
        }
        return list;
    }

    public int insert(String code, String name, boolean active) throws SQLException {
        String sql = "INSERT INTO dbo.Categories(Code,Name,IsActive) VALUES(?,?,?)";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            ps.setString(2, name.trim());
            ps.setBoolean(3, active);
            return ps.executeUpdate();
        }
    }

    public int update(long id, String code, String name, boolean active) throws SQLException {
        String sql = "UPDATE dbo.Categories SET Code=?, Name=?, IsActive=? WHERE Id=?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, code.trim());
            ps.setString(2, name.trim());
            ps.setBoolean(3, active);
            ps.setLong(4, id);
            return ps.executeUpdate();
        }
    }

    public int delete(long id) throws SQLException {
        String sql = "DELETE FROM dbo.Categories WHERE Id=?";
        try (Connection c = ConnectDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }
}
