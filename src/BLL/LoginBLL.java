package BLL;

import DAL.UserDAL;
import DTO.UserDTO;

public class LoginBLL {
    private UserDAL userDAL = new UserDAL();

    // Hàm kiểm tra login (không hash nữa)
    public UserDTO login(String username, String password) {
        UserDTO user = userDAL.getUserByUsername(username);
        if (user != null) {
            // So sánh trực tiếp mật khẩu thường
            if (password.equals(user.getPassword())) {
                return user;
            }
        }
        return null;
    }
}
