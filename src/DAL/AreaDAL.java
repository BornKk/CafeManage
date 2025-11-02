package DAL;

import DTO.AreaDTO;
import java.sql.*;
import java.util.*;

public class AreaDAL {

    private static long toLong(String s){ try{ return Long.parseLong(String.valueOf(s).trim()); }catch(Exception e){ return 0L; } }

    public List<AreaDTO> getAll(){
        List<AreaDTO> list = new ArrayList<>();
        String sql = "SELECT Id, Code, Name, IsActive FROM dbo.Areas ORDER BY Code";
        try(Connection c = ConnectDB.getConnection();
            PreparedStatement ps = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
            while(rs.next()){
                list.add(new AreaDTO(
                        String.valueOf(rs.getLong("Id")),
                        rs.getString("Code"),
                        rs.getString("Name"),
                        rs.getBoolean("IsActive")));
            }
        }catch(Exception e){ e.printStackTrace(); }
        return list;
    }

    public int insert(String code, String name, boolean active) throws SQLException{
        String sql="INSERT INTO dbo.Areas(Code,Name,IsActive) VALUES(?,?,?)";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, code.trim()); ps.setString(2, name.trim()); ps.setBoolean(3, active);
            return ps.executeUpdate();
        }
    }

    public int update(String id, String code, String name, boolean active) throws SQLException{
        String sql="UPDATE dbo.Areas SET Code=?, Name=?, IsActive=? WHERE Id=?";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setString(1, code.trim()); ps.setString(2, name.trim()); ps.setBoolean(3, active); ps.setLong(4, toLong(id));
            return ps.executeUpdate();
        }
    }

    public int delete(String id) throws SQLException{
        String sql="DELETE FROM dbo.Areas WHERE Id=?";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1, toLong(id));
            return ps.executeUpdate();
        }
    }
}
