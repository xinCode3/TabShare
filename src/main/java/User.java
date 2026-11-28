import java.io.Serializable;
import java.util.ArrayList;

public class User implements Serializable {

    private final String email;
    private final String password;
    private final ArrayList<Group> groups = new ArrayList<>();
    private boolean isOnline = false;

    public User(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public ArrayList<Group> getGroups() {
        return groups;
    }

    public void addGroup(Group group) {
        groups.add(group);
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }
    public void setOnlineStatus(boolean state) {
        isOnline = state;
    }
    public boolean isOnline() {
        return isOnline;
    }
    public String toString() {
        return "User: " + email + " Online: " + isOnline;
    }
}