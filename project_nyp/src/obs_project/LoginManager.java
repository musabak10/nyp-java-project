package obs_project;

import javax.security.auth.login.LoginException;
import java.util.HashMap;
import java.util.Map;

// AI: Claude Code (Opus 5.6) [except login] — reviewed by <name>, 23.12.2026 — id was changed to String, login was written by the group
public class LoginManager {
    private final Map<String, Person> users;

    public LoginManager() {
        this.users = new HashMap<>();
    }

    public Map<String, Person> getUsers() {
        return users;
    }

    public Person login(String id, String password) throws LoginException {
        Person person = users.get(id);
        if(person != null ) {
            if(person.getPassword().equals(password)) {
                return person;
            }else {
                throw new LoginException("The user id or password is incorrect!");
            }
        }else {
            throw new LoginException("The user id or password is incorrect!");
        }

    }
}
