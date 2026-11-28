import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;
import java.util.Stack;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Server {
    //file directory can be changed per system as needed
    private static final File USERDATAFILE =
            new File("/home/gene/Documents/TabShare/src/main/resources/userdata.txt");
    private static final File GROUPDATAFILE =
            new File("/home/gene/Documents/TabShare/src/main/resources/groupdata.txt");
    private static final File NOTIFICATIONDATAFILE =
            new File("/home/gene/Documents/TabShare/src/main/resources/notificationdata.txt");
    private static final int PORT = 7777;

    public static HashMap<String, User> users = new HashMap<>();
    public static HashMap<String, Group> groups = new HashMap<>();

    private static HashMap<String, Stack<Notification>> notifications = new HashMap<>();

    private static ServerSocket server;
    private static ArrayList<ClientHandler> clients = new ArrayList<>();
    private static ExecutorService service = Executors.newFixedThreadPool(25);

    static {
        loadUserData();
        loadGroupData();
        loadNotificationData();
        startserver();
    }

    private static void startserver() {
        try {
            server = new ServerSocket(PORT);
            System.out.println("Server is online!");
        } catch(IOException e) {
            System.out.println(e.getCause());
        }
    }

    private static void shutdownServer() {
        try {
            saveUserData();
            saveGroupData();
            saveNotificationData();
            server.close();
            service.shutdown();
            while(!clients.isEmpty()) {
                disconnectUser(clients.get(0));
            }
        } catch (IOException ex) {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private static void saveUserData() {
        try {
            PrintWriter writer = new PrintWriter(USERDATAFILE);
            synchronized(users) {
                for (User user : users.values()) {
                    writer.println(user.getEmail() + "," + user.getPassword());
                }
            }
            writer.close();
        } catch(FileNotFoundException e) {
            System.out.println("Unable to locate file to save user data");
        }
    }

    private static void loadUserData() {
        String userEmail = "";
        String userPswd = "";
        try {
            Scanner file = new Scanner(USERDATAFILE);
            while(file.hasNextLine()) {
                String[] tokens = file.nextLine().split(",");
                userEmail = tokens[0];
                userPswd = tokens[1];
                users.put(userEmail, new User(userEmail, userPswd));
            }
        } catch(FileNotFoundException e) {
            System.out.print("User data not properly loaded.\n> ");
        }
    }

    public static void saveGroupData() {
        try {
            PrintWriter writer = new PrintWriter(GROUPDATAFILE);
            synchronized(groups) {
                for(Group group : groups.values()) {
                    User owner = group.getOwner();
                    writer.println(owner.getEmail() + "," + group.getName()
                            + "," + group.getID());

                    ArrayList<User> users = group.getUsers();
                    for(User user : users) {
                        if(user.getEmail().equals(owner.getEmail())) continue;
                        writer.println(user.getEmail());
                    }

                    writer.println();
                    Object[] receipts = group.getReceipts();

                    for(Object obj : receipts) {
                        Receipt receipt = (Receipt) obj;
                        User receiptOwner = receipt.owner();
                        String store = receipt.store();
                        String cost = String.valueOf(receipt.cost());
                        String date = receipt.date().toString();
                        writer.println(receiptOwner.getEmail() + ","
                                + store + "," + cost + "," + date);
                }
                    writer.println();
                }
            }
            writer.close();
        } catch(FileNotFoundException e) {
            System.out.print("Unable to locate file to save user data.\n> ");
        }
    }

    public static void loadGroupData() {
        try {
            Scanner file = new Scanner(GROUPDATAFILE);
            while(file.hasNextLine()) {
                // ---------- GROUP HEADER ----------
                String line = file.nextLine().trim();

                String[] groupTokens = line.split(",");

                String ownerEmail = groupTokens[0];
                String groupName = groupTokens[1];
                String groupID = groupTokens[2];

                User owner = users.get(ownerEmail);
                if(owner == null) {
                    System.out.print("Skipping group (missing owner): " + ownerEmail + ".\n> ");
                    continue;
                }

                Group group = new Group(owner, groupName, groupID);
                groups.put(group.getID(), group);
                owner.addGroup(group);

                // ---------- USERS SECTION ----------
                while(file.hasNextLine()) {
                    line = file.nextLine().trim();

                    if(line.isEmpty()) break; // end of users section

                    User user = users.get(line);
                    if(user != null) {
                        group.addUser(user);
                        user.addGroup(group);
                    }
                }

                // ---------- RECEIPTS SECTION ----------
                while(file.hasNextLine()) {
                    line = file.nextLine().trim();

                    if(line.isEmpty()) break; // end of group

                    String[] receiptTokens = line.split(",");

                    if(receiptTokens.length != 4) continue;

                    String receiptOwnerEmail = receiptTokens[0];
                    String store = receiptTokens[1];
                    double cost = Double.parseDouble(receiptTokens[2]);
                    String[] dateTokens = receiptTokens[3].trim().split("-");

                    int year = Integer.parseInt(dateTokens[0]);
                    int month = Integer.parseInt(dateTokens[1]);
                    int day = Integer.parseInt(dateTokens[2]);

                    User receiptOwner = users.get(receiptOwnerEmail);
                    if(receiptOwner == null) continue;

                    Receipt receipt = new Receipt(receiptOwner, store,
                            cost, LocalDate.of(year, month, day));
                    group.addReceipt(receipt);
                }
            }
            file.close();
        } catch(FileNotFoundException e) {
            System.out.println("Group data file not found.");
        }
    }

    public static void saveNotificationData() {
        try {
            PrintWriter writer = new PrintWriter(NOTIFICATIONDATAFILE);
            synchronized(notifications) {
                for(Stack<Notification> noticeStack : notifications.values()) {
                    if(noticeStack.isEmpty()) continue;
                    for(Notification notice : noticeStack) {
                        if(notice.getNotice() instanceof Group group) {
                            writer.println(notice.getSender() + "," + notice.getReceiver() + "," + group.getID());
                        }
                    }
                }
            }
            writer.close();
        } catch(FileNotFoundException e) {
            System.out.print("Unable to locate file to save notification data.\n> ");
        }
    }

    public static void loadNotificationData() {
        String senderEmail = "";
        String receiverEmail = "";
        String groupID = "";
        try {
            Scanner file = new Scanner(NOTIFICATIONDATAFILE);
            while(file.hasNextLine()) {
                String[] tokens = file.nextLine().split(",");
                senderEmail = tokens[0];
                receiverEmail = tokens[1];
                groupID = tokens[2];
                if(groups.get(groupID) == null) {
                    System.out.print("Skipping notification (missing group): " + groupID + ".\n> ");
                    continue;
                }
                storeNotification(receiverEmail,
                        new Notification<Group>(senderEmail, receiverEmail, groups.get(groupID), "invite"));
            }
        } catch(FileNotFoundException e) {
            System.out.print("User data not properly loaded.\n> ");
        }
    }

    public static void storeNotification(String userEmail, Notification notice) {
        if(!notifications.containsKey(userEmail)){
            notifications.put(userEmail, new Stack<Notification>());
        }
        notifications.get(userEmail).push(notice);
    }

    public static Stack<Notification> getNotifications(String userEmail) {
        return notifications.get(userEmail);
    }

    public static void notifyUser(String userEmail, Notification notice) {
        for(ClientHandler client : clients) {
            if(client.user != null && client.user.getEmail().equals(userEmail)) {
                try {
                    synchronized(client.out) {
                        client.out.writeObject(notice);
                        client.out.flush();
                        client.out.reset();
                    }
                } catch(IOException e) {
                    System.out.print("Error occurred sending notification.\n> ");
                    e.printStackTrace();
                }
            }
        }
    }

    public static void disconnectUser(ClientHandler client) {
        synchronized(clients) {
            client.close();
            if (clients.remove(client))
                System.out.print("Client logged off.\n> ");
        }
    }

    public static void addUserToGroup(User userToAdd, String groupID) {
        Group group = groups.get(groupID);
        if(group == null || userToAdd == null) return;
        synchronized(group) {
            group.addUser(userToAdd);
        } synchronized(userToAdd) {
            userToAdd.addGroup(group);
        }
        ArrayList<User> usersInGroup = group.getUsers();
        for (User user : usersInGroup) {

            if(user.isOnline() &&
                    !user.getEmail().equals(userToAdd.getEmail())) {
                for(ClientHandler client : clients) {
                    if(client.user == null) continue;
                    if(client.user.getEmail().
                            equals(user.getEmail())) {
                        try {
                            synchronized(client.out) {
                                client.out.writeObject(group);
                                client.out.flush();
                                client.out.reset();
                            }
                            System.out.print("Sent updated group to: "
                                    + user.getEmail() + ".\n> ");
                        } catch(IOException e) {
                            System.out.print("Error sending update group "
                                    + "the users a part of it.\n> ");
                        }
                    }
                }
            }
        }
    }

    public static void printUsers() {
        System.out.println(users);
    }

    public static void printUserGroups(String userEmail) {
        if(users.containsKey(userEmail)) {
            System.out.println(users.get(userEmail).getGroups());
        }

    }

    public static void printGroups() {
        System.out.println(groups);
    }

    public static void printNotifications() {
        System.out.println(notifications);
    }

    private static void listen() {
        while(!server.isClosed()) {
            try {
                System.out.print("listening for client...\n> ");
                Socket clientConnection = server.accept();
                ClientHandler newClient = new ClientHandler(clientConnection);
                clients.add(newClient);
                service.submit(newClient);
                System.out.print("A client has connected @" +
                        clientConnection.getInetAddress().getHostAddress() + "\n> ");
            } catch(SocketException e) {
                return;
            } catch(IOException e) {
                System.out.print("Client failed to connected.\n> ");
            }
        }
    }

    public static void main(String[] args) {
        Thread serverInterface = new Thread(new Runnable() {
            @Override
            public void run() { Server.listen(); }
        });
        serverInterface.start();
        String input = "";
        Scanner key = new Scanner(System.in);

        while(true) {

            input = key.nextLine();
            switch(input) {
                case "shutdown":
                    Server.shutdownServer();
                    System.out.println("Everything has been shutdown.");
                    return;
                case "online":
                    System.out.println(clients);
                    break;
                case "users":
                    printUsers();
                    break;
                case "groups":
                    printGroups();
                    break;
                case "get user groups":
                case "get user group":
                case "get user g":
                case "getusergroups":
                case "getusergroup":
                case "getuserg":
                    System.out.print("Enter user email: ");
                    printUserGroups(key.nextLine());
                    break;
                case "notices":
                case "notifcations":
                    printNotifications();
                    break;
            }
            System.out.print("> ");
        }
    }
}