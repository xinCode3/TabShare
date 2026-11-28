import java.io.Serializable;
import java.util.ArrayList;
import java.util.UUID;

public class Group implements Serializable {

    private User owner;
    private String name;
    private final String ID;
    private ArrayList<User> users;
    private ArrayList<Receipt> receipts;

    public Group(User user) {
        owner = user;
        this.ID = UUID.randomUUID().toString();
        users = new ArrayList();
        receipts = new ArrayList();
        users.add(user);
    }

    public Group(User user, String name) {
        this.owner = user;
        this.name = name;
        this.ID = UUID.randomUUID().toString();
        users = new ArrayList<User>();
        receipts = new ArrayList<Receipt>();
        users.add(user);
    }
    public Group(User user, String name, String ID) {
        this.owner = user;
        this.name = name;
        this.ID = ID;
        users = new ArrayList();
        receipts = new ArrayList();
        users.add(user);
    }

    public void addUser(User user) {
        users.add(user);
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public User getOwner() {
        return owner;
    }

    public String getName() {
        return name;
    }

    public String getID() {
        return ID;
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void addReceipt(Receipt receipt) {
        receipts.add(receipt);
    }

    public Object[] getReceipts() {
        return receipts.toArray();
    }

    public void setName(String name) {
        this.name = name;
    }
    @Override
    public String toString() {
        return "Group Name: " + name + ", Group Owner: " + owner.getEmail() + ", Users: " + users.toString()
                + ", Receipts: " + receipts.toString();
    }
}