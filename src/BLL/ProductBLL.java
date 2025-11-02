package BLL;

import DAL.ProductDAL;
import DTO.CategoryDTO;
import DTO.ProductDTO;
import java.util.List;

public class ProductBLL {
    private final ProductDAL dal = new ProductDAL();

    public List<ProductDTO> listByCategory(String categoryId) {
        CategoryDTO c = new CategoryDTO();
        c.setId(categoryId);           // DTO.id là String
        return dal.getProductsByCategory(c);
    }

    // alias cho code cũ nếu bạn đã gọi tên này trước đây
    public List<ProductDTO> listActiveByCategoryId(String categoryId) {
        return listByCategory(categoryId);
    }

    public boolean codeExists(String code) { return dal.existsCode(code); }
    public boolean codeExists(String code, String excludeId) { return dal.existsCodeExceptId(code, excludeId); }

    public int add(String categoryId, String code, String name, double price, boolean active) throws Exception {
        long cid = toLong(categoryId);
        if (cid<=0) throw new IllegalArgumentException("Chưa chọn Category");
        if (code==null || code.trim().isEmpty() || name==null || name.trim().isEmpty())
            throw new IllegalArgumentException("Thiếu mã/tên");
        if (price<0) throw new IllegalArgumentException("Đơn giá không hợp lệ");
        return dal.insert(cid, code, name, price, active);
    }

    public int update(String id, String categoryId, String code, String name, double price, boolean active) throws Exception {
        long lid=toLong(id), cid=toLong(categoryId);
        if (lid<=0) throw new IllegalArgumentException("Id không hợp lệ");
        if (cid<=0) throw new IllegalArgumentException("Chưa chọn Category");
        if (code==null || code.trim().isEmpty() || name==null || name.trim().isEmpty())
            throw new IllegalArgumentException("Thiếu mã/tên");
        if (price<0) throw new IllegalArgumentException("Đơn giá không hợp lệ");
        return dal.update(lid, cid, code, name, price, active);
    }

    public int delete(String id) throws Exception {
        long lid = toLong(id);
        if (lid<=0) throw new IllegalArgumentException("Id không hợp lệ");
        return dal.delete(lid);
    }

    private static long toLong(String s) {
        try { return Long.parseLong(String.valueOf(s).trim()); }
        catch (Exception e) { return 0L; }
    }
}
