// Fake API để nhận yêu cầu thôi

public class AuthController {

    private UserService userService = new UserService();

    // giả lập POST /register
    public String register(User user) {
        return userService.register(user);
    }

    // giả lập POST /login
    public User login(String username, String password) {
        return userService.login(username, password);
    }
}