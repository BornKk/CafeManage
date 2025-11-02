/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DAL;

import DTO.CafeTableDTO;
import java.sql.*;
import java.util.*;

public class CafeTableDAL {

    private static long toLong(String s){ try{ return Long.parseLong(String.valueOf(s).trim()); }catch(Exception e){ return 0L; } }

    public List<CafeTableDTO> findByArea(String areaId){
        List<CafeTableDTO> list = new ArrayList<>();
        String sql = "SELECT Id, AreaId, Code, Name, Status, IsActive FROM dbo.CafeTables WHERE AreaId=? ORDER BY Code";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1, toLong(areaId));
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    list.add(new CafeTableDTO(
                            String.valueOf(rs.getLong("Id")),
                            String.valueOf(rs.getLong("AreaId")),
                            rs.getString("Code"),
                            rs.getString("Name"),
                            rs.getString("Status"),
                            rs.getBoolean("IsActive")));
                }
            }
        }catch(Exception e){ e.printStackTrace(); }
        return list;
    }

    public int insert(String areaId, String code, String name, String status, boolean active) throws SQLException{
        String sql="INSERT INTO dbo.CafeTables(AreaId,Code,Name,Status,IsActive) VALUES(?,?,?,?,?)";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1, toLong(areaId)); ps.setString(2, code.trim()); ps.setString(3, name.trim());
            ps.setString(4, status); ps.setBoolean(5, active);
            return ps.executeUpdate();
        }
    }

    public int update(String id, String areaId, String code, String name, String status, boolean active) throws SQLException{
        String sql="UPDATE dbo.CafeTables SET AreaId=?, Code=?, Name=?, Status=?, IsActive=? WHERE Id=?";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1, toLong(areaId)); ps.setString(2, code.trim()); ps.setString(3, name.trim());
            ps.setString(4, status); ps.setBoolean(5, active); ps.setLong(6, toLong(id));
            return ps.executeUpdate();
        }
    }

    public int delete(String id) throws SQLException{
        String sql="DELETE FROM dbo.CafeTables WHERE Id=?";
        try(Connection c=ConnectDB.getConnection(); PreparedStatement ps=c.prepareStatement(sql)){
            ps.setLong(1, toLong(id));
            return ps.executeUpdate();
        }
    }
}

