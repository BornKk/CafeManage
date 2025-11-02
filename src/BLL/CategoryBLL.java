package BLL;

import DAL.CategoryDAL;
import DTO.CategoryDTO;
import java.util.List;

public class CategoryBLL {
    private final CategoryDAL dal = new CategoryDAL();

    // Trả về TẤT CẢ category (không lọc) để không bị “mất dòng” khi inactive
    public List<CategoryDTO> listActive() {
        return dal.getAllCategories();
    }

    public int add(String code, String name, boolean active) throws Exception {
        if (code == null || code.trim().isEmpty() ||
            name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã/Tên nhóm trống");
        }
        return dal.insert(code, name, active);
    }

    public int update(String id, String code, String name, boolean active) throws Exception {
        long lid = toLong(id);
        if (lid <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        if (code == null || code.trim().isEmpty() ||
            name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã/Tên nhóm trống");
        }
        return dal.update(lid, code, name, active);
    }

    public int delete(String id) throws Exception {
        long lid = toLong(id);
        if (lid <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        return dal.delete(lid);
    }

    private static long toLong(String s) {
        try {
            return Long.parseLong(String.valueOf(s).trim());
        } catch (Exception e) {
            return 0L;
        }
    }
}
