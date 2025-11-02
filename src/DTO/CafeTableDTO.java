/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

public class CafeTableDTO {
    private String id;
    private String areaId;
    private String code;
    private String name;
    private String status;
    private boolean isActive;

    public CafeTableDTO(String id, String areaId, String code, String name, String status, boolean isActive) {
        this.id = id;
        this.areaId = areaId;
        this.code = code;
        this.name = name;
        this.status = status;
        this.isActive = isActive;
    }

    public String getId() { return id; }
    public String getAreaId() { return areaId; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getStatus() { return status; }

    public void setId(String id) {
        this.id = id;
    }

    public void setAreaId(String areaId) {
        this.areaId = areaId;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIsActive(boolean isActive) {
        this.isActive = isActive;
    }
    public boolean isActive() { return isActive; }

    public void setStatus(String status) {
        this.status = status;
    }

   
}