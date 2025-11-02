package DTO;

public class UserDTO {
    private String id;
    private String username;
    private String password;
    private String role;

    public UserDTO(String id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public UserDTO() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; } 
    public String getRole() { return role; }
    public String getId(){ return id; }
        
}
