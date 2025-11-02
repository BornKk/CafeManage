package DAL;

import DAL.ConnectDB;
import DTO.OrderDTO;
import DTO.OrderItemDTO;
import java.sql.*;
import java.util.logging.Logger;
import java.util.logging.Level;

public class OrderDAL {
    private static final Logger logger = Logger.getLogger(OrderDAL.class.getName());

    // Helper: convert String -> Long (xử lý null và lỗi)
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

    public boolean createOrder(OrderDTO order) {
        String sql = "INSERT INTO Orders (TableId, OpenedBy, Status, OpenedAt) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, toLong(order.getTableId()));   // TableId BIGINT
            stmt.setLong(2, toLong(order.getOpenedBy())); // OpenedBy BIGINT
            stmt.setString(3, order.getStatus());
            stmt.setTimestamp(4, Timestamp.valueOf(order.getOpenedAt()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                logger.severe("Tạo order thất bại!");
                return false;
            }

            // Lấy Id tự tăng từ DB
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    order.setId(String.valueOf(rs.getLong(1)));
                }
            }

            // Lưu từng OrderItem
            if (order.getItems() != null) {
                OrderItemsDAL itemsDAL = new OrderItemsDAL();
                for (OrderItemDTO item : order.getItems()) {
                    item.setOrderId(order.getId());
                    itemsDAL.addOrderItem(item);
                }
            }

            return true;

        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Lỗi tạo order: ", ex);
            return false;
        }
    }

    public OrderDTO getOpenOrderByTable(String tableId) {
        String sql = "SELECT TOP 1 * FROM Orders WHERE TableId = ? AND Status = 'OPEN'";
        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, toLong(tableId));
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                OrderDTO order = new OrderDTO();
                order.setId(String.valueOf(rs.getLong("Id")));
                order.setTableId(String.valueOf(rs.getLong("TableId")));
                order.setOpenedBy(String.valueOf(rs.getLong("OpenedBy")));
                order.setStatus(rs.getString("Status"));
                order.setOpenedAt(rs.getTimestamp("OpenedAt").toLocalDateTime());
                return order;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Lỗi getOpenOrderByTable: ", e);
        }
        return null;
    }

    public String getOpenOrderIdByTable(String tableId) {
        String sql = "SELECT Id FROM Orders WHERE TableId = ? AND Status = 'OPEN'";
        try (Connection conn = ConnectDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, toLong(tableId));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return String.valueOf(rs.getLong("Id"));
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Lỗi getOpenOrderIdByTable: ", e);
        }
        return null;
    }
}
