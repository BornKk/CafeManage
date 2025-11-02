package BLL;

import DAL.AreaDAL;
import DTO.AreaDTO;
import java.util.List;

public class AreaBLL {
    private final AreaDAL dal = new AreaDAL();

    /** Trả về TẤT CẢ Khu (không lọc) để không “mất dòng” khi inactive */
    public List<AreaDTO> list(){ return dal.getAll(); }

    public void add(String code, String name, boolean active) throws Exception{
        if(code==null || code.isBlank() || name==null || name.isBlank())
            throw new IllegalArgumentException("Mã/Tên khu không được trống");
        dal.insert(code, name, active);
    }

    public void update(String id, String code, String name, boolean active) throws Exception{
        if(id==null || id.isBlank()) throw new IllegalArgumentException("Id khu không hợp lệ");
        if(code==null || code.isBlank() || name==null || name.isBlank())
            throw new IllegalArgumentException("Mã/Tên khu không được trống");
        dal.update(id, code, name, active);
    }

    public void delete(String id) throws Exception{
        if(id==null || id.isBlank()) throw new IllegalArgumentException("Id khu không hợp lệ");
        dal.delete(id);
    }
}
