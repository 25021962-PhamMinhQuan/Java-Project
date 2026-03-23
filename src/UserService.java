public class UserService {

    private UserDAO userDAO = new UserDAO();

    public String register(User user) {
        if (userDAO.findByUsername(user.getUsername()) != null) {
            return "Username already exists";
        }
        // sau khi ktra xem tên user này đã tồn tại chx thì sẽ đến đoạn đki và lưu
        userDAO.save(user);
        return "Register success";
    }

    public User login(String username, String password) {
        User user = userDAO.findByUsername(username);
        // lấy cái object user ra nếu ko tồn tại thì là do tài khỏan không tồn tại thôi
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        // nếu password lấy ra từ object user ko = các password được nhập thì sai
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Wrong password");
        }
        // Nếu qua 2 bước trên mà chương trình ko bị throw mấy cái lỗi ra thì trả về user thôi.
        return user;
    }
}