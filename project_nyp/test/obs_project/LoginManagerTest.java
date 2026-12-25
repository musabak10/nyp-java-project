package obs_project;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import javax.security.auth.login.LoginException;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Code (Opus 5.6) [skeleton only] — reviewed by <name>, 25.12.2026 — the group chose the inputs and expected results
class LoginManagerTest {
    private final LoginManager loginManager = new LoginManager();

    @Test
    void correctPassword() throws LoginException {
        Student student = TestData.student("S1");
        loginManager.getUsers().put(student.getId(), student);

        Person person = loginManager.login("S1", "password");

        assertSame(student, person);
    }

    @Test
    void wrongPassword() {
        Student student = TestData.student("S1");
        loginManager.getUsers().put(student.getId(), student);

        assertThrows(LoginException.class, () -> loginManager.login("S1", "pzword"));
    }
}
