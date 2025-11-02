package DAL;

import DTO.OrderItemDTO;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import java.util.logging.Level;

public class OrderItemsDAL {
    private static final Logger logger = Logger.getLogger(OrderItemsDAL.class.getName());

    // Helper: chuyển String -> Long
    private Long toLong(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            logger.warning("Không thể parse Long từ: " + value);
            return null;
        }
    }

    // Thêm order item
public void addOrderItem(OrderItemDTO item) {
    // Không còn ProductName nữa, chỉ lưu OrderId, ProductId, Qty, UnitPrice
    String sql = "INSERT INTO OrderItems (OrderId, ProductId, Qty, UnitPrice) " +
                 "SELECT ?, p.Id, ?, p.UnitPrice " +
                 "FROM Products p WHERE p.Id = ?";

    try (Connection conn = ConnectDB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setLong(1, Long.parseLong(item.getOrderId()));   // OrderId
        ps.setInt(2, item.getQty());                        // Qty
        ps.setLong(3, Long.parseLong(item.getProductId())); // ProductId

        ps.executeUpdate();

    } catch (SQLException e) {
        logger.log(Level.SEVERE, "Lỗi thêm OrderItem: ", e);
    }
}



    // Lấy danh sách items theo OrderId
public List<OrderItemDTO> getItemsByOrderId(String orderId) {
    List<OrderItemDTO> list = new ArrayList<>();
    String sql = "SELECT oi.Id, oi.OrderId, oi.ProductId, oi.Qty, oi.UnitPrice, " +
                 "       p.Name AS ProductName " +
                 "FROM OrderItems oi " +
                 "JOIN Products p ON oi.ProductId = p.Id " +
                 "WHERE oi.OrderId = ?";

    try (Connection conn = ConnectDB.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setLong(1, Long.parseLong(orderId));
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            OrderItemDTO item = new OrderItemDTO();
            item.setId(String.valueOf(rs.getLong("Id")));
            item.setOrderId(String.valueOf(rs.getLong("OrderId")));
            item.setProductId(String.valueOf(rs.getLong("ProductId")));
            item.setQty(rs.getInt("Qty"));
            item.setUnitPrice(rs.getDouble("UnitPrice"));
            item.setProductname(rs.getString("ProductName")); // lấy từ Products
            list.add(item);
        }
    } catch (SQLException e) {
        logger.log(Level.SEVERE, "Lỗi lấy OrderItems: ", e);
    }

    return list;
}

}
