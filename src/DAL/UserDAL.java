package DAL;

import DTO.UserDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAL {
    public String getIdByUsername(String username) {
    String sql = "SELECT Id FROM Users WHERE Username = ?";
    try (Connection conn = ConnectDB.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) return rs.getString("Id");
    } catch (Exception e) { e.printStackTrace(); }
    return null;
}

    public UserDTO getUserByUsername(String username) {
        String sql = "SELECT Id, Username, Password, Role FROM Users WHERE Username=?";
        try (Connection con = ConnectDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return new UserDTO(
                    rs.getString("Id"),
                    rs.getString("Username"),
                    rs.getString("Password"),  
                    rs.getString("Role")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; 
    }
}
