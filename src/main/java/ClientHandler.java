import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.Stack;

/*This class will be used to handle communication on the server-side to the
client*/
public class ClientHandler implements Runnable {

    Socket clientConnection;
    ObjectOutputStream out;
    ObjectInputStream in;
    User user;
    String delimiter = ",";

    public ClientHandler(Socket connection) {
        this.clientConnection = connection;
        try {
            out = new ObjectOutputStream(connection.getOutputStream());
            in = new ObjectInputStream(connection.getInputStream());
        } catch(IOException e) {}
    }

    public void close() {
        if(!clientConnection.isClosed()){
            try {
                out.writeObject("close");
                clientConnection.close();
                in.close();
                out.close();
                if(user != null) {
                    user.setOnlineStatus(false);
                    user = null;
                }
            } catch(SocketException e) {
                System.out.println("Socket exception when closing server-to-client"
                        + " socket.\n >");
            } catch(IOException e) {
                System.out.println("IOException occurred when closing "
                        + "server-to-client connection.\n >");
            }
        }
    }
    public void sendmsg(String msg) {
        try {
            out.writeObject(msg);
        } catch(IOException e) {
            System.out.print("Error occurred when sending message to client.\n> ");
            e.printStackTrace();
        }
    }
    @Override
    public void run() {
        Object rawData = null;
        while(!clientConnection.isClosed()) {
            try {
                rawData = in.readObject();
            } catch(IOException e) {
                return;
            } catch(ClassNotFoundException ex) {

            }
            if(rawData == null) continue;
            if(rawData instanceof Group group) {
                group.getUsers().clear();
                group.setOwner(user);
                group.addUser(user);
                synchronized(Server.groups) {
                    Server.groups.put(group.getID(), group);
                }
                user.addGroup(group);
                System.out.print(group + "\n> ");
                continue;
            }
            if(rawData instanceof String clientData) {
                String[] tokens = clientData.split(delimiter);
                switch_case : switch(tokens[0]) {
                    case "login": {
                        System.out.print("Received login request.\n> ");
                        String clientEmail = tokens[1];
                        String clientPswd = tokens[2];
                        User loginUser = null;
                        synchronized(Server.users) {
                            loginUser = Server.users.get(clientEmail);
                        }
                        if(loginUser == null) {
                            System.out.print("User account doesn't exist"
                                    + " or the email/password is wrong.\n> ");
                            sendmsg("login failed");
                            break;
                        }
                        synchronized(loginUser) {
                            if(loginUser.isOnline()) {
                                sendmsg("This user is already online somewhere else!");
                                break;
                            }
                            if(!loginUser.checkPassword(clientPswd)) {
                                sendmsg("login failed");
                                break;
                            }
                            this.user = loginUser;
                            user.setOnlineStatus(true);
                        }
                        try {
                            out.writeObject(user);
                        } catch(IOException e) {
                            System.out.print("Error occurred when sending user data " +
                                    "to client upon login.\n> ");
                        }
                        Stack<Notification> noticesToSend = null;
                        Stack<Notification> userNotices =
                                Server.getNotifications(user.getEmail());
                        if(userNotices != null) {
                            synchronized(userNotices) {
                                if(!userNotices.isEmpty()) {
                                    noticesToSend = new Stack<>();
                                    noticesToSend.addAll(userNotices);
                                    userNotices.clear();
                                }
                            }
                        }
                        if(noticesToSend != null) {
                            try {
                                out.writeObject(noticesToSend);
                            } catch(IOException e) {
                                System.out.print("Error occurred when sending notifications to client" +
                                        "upon login.\n> ");
                            }
                        }
                        break;
                    }
                    case "signup": {
                        synchronized(Server.users) {
                            if(Server.users.get(tokens[1]) == null) {
                                Server.users.put(tokens[1], new User(tokens[1], tokens[2]));
                            } else {
                                sendmsg("Email already exists");
                            }
                        }
                        break;
                    }
                    case "logout": {
                        synchronized(user) {
                            this.user.setOnlineStatus(false);
                        }
                        this.user = null;
                        break;
                    }
                    case "invite user": {
                        String senderEmail = tokens[1];
                        String userEmail = tokens[2];
                        String groupID = tokens[3];

                        if(!Server.users.containsKey(userEmail)) {
                            sendmsg("User does not exist.");
                            break;
                        }

                        boolean alreadyInvited = false;
                        Stack<Notification> userNotices = Server.getNotifications(userEmail);
                        if(userNotices != null) {
                            for(Notification notice : userNotices) {
                                if(notice.getNotice() instanceof Group group) {
                                    if(group.getID().equals(groupID)) {
                                        alreadyInvited = true;
                                        break;
                                    }
                                }
                            }
                        }
                        if(alreadyInvited) {
                            sendmsg("This user has already been invited to this group");
                            break;
                        }
                        if(Server.users.get(userEmail).isOnline()) {
                            Server.notifyUser(userEmail,
                                    new Notification<Group>(senderEmail, userEmail,
                                            Server.groups.get(groupID), "invite"));
                        } else {
                            Server.storeNotification(userEmail,
                                    new Notification<Group>(senderEmail, userEmail,
                                            Server.groups.get(groupID), "invite"));
                        }
                        break;
                    }
                    case "accepted": {
                        Server.addUserToGroup(this.user, tokens[1]);
                        break;
                    }
                    case "close": {
                        Server.disconnectUser(this);
                        return;
                    }
                }
            }
        }
    }
    @Override
    public String toString() {
        if(user != null) return user.toString();
        return super.toString() + " is not logged in";
    }
}