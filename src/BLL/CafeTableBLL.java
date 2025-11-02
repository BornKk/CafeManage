package BLL;

import DAL.CafeTableDAL;
import DTO.CafeTableDTO;
import java.util.*;

public class CafeTableBLL {
    private final CafeTableDAL dal = new CafeTableDAL();
    public static final Set<String> ALLOWED_STATUS = Set.of("EMPTY","ORDERED","UNAVAILABLE");

    public List<CafeTableDTO> listByArea(String areaId){ return dal.findByArea(areaId); }

    public void add(String areaId, String code, String name, String status, boolean active) throws Exception{
        if(areaId==null || areaId.isBlank()) throw new IllegalArgumentException("Chưa chọn Khu");
        if(code==null || code.isBlank()) throw new IllegalArgumentException("Mã bàn trống");
        if(!ALLOWED_STATUS.contains(status)) status="EMPTY";
        dal.insert(areaId, code, name==null?"" : name, status, active);
    }

    public void update(String id, String areaId, String code, String name, String status, boolean active) throws Exception{
        if(id==null || id.isBlank()) throw new IllegalArgumentException("Id bàn không hợp lệ");
        if(areaId==null || areaId.isBlank()) throw new IllegalArgumentException("Chưa chọn Khu");
        if(code==null || code.isBlank()) throw new IllegalArgumentException("Mã bàn trống");
        if(!ALLOWED_STATUS.contains(status)) status="EMPTY";
        dal.update(id, areaId, code, name==null?"" : name, status, active);
    }

    public void delete(String id) throws Exception{
        if(id==null || id.isBlank()) throw new IllegalArgumentException("Id bàn không hợp lệ");
        dal.delete(id);
    }
}
