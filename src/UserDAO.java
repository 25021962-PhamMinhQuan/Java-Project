// tạm thời cho chưa dùng data base thật

import java.util.HashMap;
import java.util.Map;

public class UserDAO {
    // chỗ này là nó đang tạo một MAP để lưu user với key = tên và value = toàn bộ cái object user luôn
    private Map<String, User> users = new HashMap<>();

    public void save(User user) {
        users.put(user.getUsername(), user);
    }

    // cnay nó sẽ dùng tên hay là key dó để lấy ra cái object user
    public User findByUsername(String username) {
        return users.get(username);
    }
}