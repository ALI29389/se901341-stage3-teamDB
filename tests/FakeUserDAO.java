import dao.UserDAO;
import model.User;

import java.util.ArrayList;
import java.util.List;

// fake Users table in memory, so the tests don't need MySQL
public class FakeUserDAO extends UserDAO {

    private List<User> users = new ArrayList<>();

    public void addUser(User user) {
        users.add(user);
    }

    @Override
    public User findByUsername(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) {
                return u;
            }
        }
        return null;
    }

    @Override
    public User findById(int userId) {
        for (User u : users) {
            if (u.getUserId() == userId) {
                return u;
            }
        }
        return null;
    }
}
