package BLL;

import DAL.SupplierDAL;
import DTO.SupplierDTO;
import java.util.List;

public class SupplierBLL {
    private final SupplierDAL dal = new SupplierDAL();

    /** Trả về TẤT CẢ NCC (không lọc IsActive) */
    public List<SupplierDTO> list() {
        return dal.getAll();
    }

    public int add(String name, String phone, String address, boolean active) throws Exception {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Tên nhà cung cấp trống");
        return dal.insert(name, phone, address, active);
    }

    public int update(String id, String name, String phone, String address, boolean active) throws Exception {
        long lid = toLong(id);
        if (lid <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Tên nhà cung cấp trống");
        return dal.update(lid, name, phone, address, active);
    }

    public int delete(String id) throws Exception {
        long lid = toLong(id);
        if (lid <= 0) throw new IllegalArgumentException("Id không hợp lệ");
        return dal.delete(lid);
    }

    private static long toLong(String s) {
        try { return Long.parseLong(String.valueOf(s).trim()); }
        catch (Exception e) { return 0L; }
    }
}
