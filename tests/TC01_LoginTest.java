import model.User;
import org.junit.Before;
import org.junit.Test;
import service.AuthService;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

// TC-01 (FR-1, NFR-3): login and roles
public class TC01_LoginTest {

    private AuthService authService;

    @Before
    public void setUp() {
        SampleData data = new SampleData();
        authService = new AuthService(data.users);
    }

    @Test
    public void playerCanLoginWithCorrectPassword() throws Exception {
        User user = authService.login("ali", "ali123");
        assertEquals("Player", user.getRole());
        System.out.println("TC-01 Pass: ali logged in, role = " + user.getRole());
    }

    @Test
    public void adminLoginGivesAdminRole() throws Exception {
        User user = authService.login("admin", "admin123");
        assertEquals("Admin", user.getRole());
        System.out.println("TC-01 Pass: admin logged in, role = " + user.getRole());
    }

    @Test
    public void wrongPasswordIsRejected() throws Exception {
        try {
            authService.login("ali", "wrongpass");
            fail("login should fail");
        } catch (IllegalArgumentException e) {
            assertEquals("Wrong username or password", e.getMessage());
            System.out.println("TC-01 Pass: wrong password -> \"" + e.getMessage() + "\"");
        }
    }

    @Test
    public void emptyFieldsAreRejected() throws Exception {
        try {
            authService.login("", "");
            fail("login should fail");
        } catch (IllegalArgumentException e) {
            assertEquals("Please enter your username and password", e.getMessage());
            System.out.println("TC-01 Pass: empty fields -> \"" + e.getMessage() + "\"");
        }
    }
}
