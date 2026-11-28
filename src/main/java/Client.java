import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Stack;
import javax.swing.JOptionPane;

public class Client implements Runnable {

    private static final int PORT = 7777;
    Socket serverConnection;
    ObjectOutputStream out;
    ObjectInputStream in;
    User user;
    ClientUI wn;

    public Client(ClientUI wn) {
        try {
            this.wn = wn;
            serverConnection = new Socket("localhost", PORT);
            System.out.println("connected @"
                    + serverConnection.getInetAddress().getHostAddress());

            out = new ObjectOutputStream(serverConnection.getOutputStream());
            in = new ObjectInputStream(serverConnection.getInputStream());

        } catch(UnknownHostException e) {
            System.out.println("UnknowHostException occurred.");
            wn.dispose();
        } catch(IOException e) {
            System.out.println("Server is down.");
            JOptionPane.showMessageDialog(wn, "Server is not online.\nTry again later.", "Tab Share",
                    JOptionPane.ERROR_MESSAGE);
            wn.dispose();
        }
    }

    public void login(String email, String pswd) {
        try {
            System.out.println("Logging on...");
            out.writeObject("login," + email + "," + pswd);
        } catch(IOException exp) {
            System.out.println("IOException occurred while logging on: "
                    + exp.getMessage());
        }
    }

    public void logout() {
        try {
            System.out.println("Logging out...");
            out.writeObject("logout");
            user = null;
        } catch(IOException exp) {
            System.out.println("IOException occurred while logging out: "
                    + exp.getMessage());
        }
    }

    public void signup(String email, String pswd) {
        try {
            System.out.println("Sending data to server...");
            out.writeObject("signup," + email + "," + pswd);
        } catch(IOException exp) {
            System.out.println("IOException occurred while logging on: "
                    + exp.getMessage());
        }
    }

    public void sendGroup(Group group) {
        try {
            out.writeObject(group);
            out.flush();
        } catch(IOException ex) {
            System.out.println("IOException occurred while sending group data to server: "
                    + ex.getMessage());
        }
    }

    public void inviteUser(String senderEmail, String groupID, String userEmail) {
        try {
            out.writeObject("invite user," + senderEmail + "," + userEmail + "," + groupID);
            out.flush();
            out.reset();
            System.out.println("Invitation request sent to: " + userEmail);
        } catch(IOException ex) {
            System.out.println("IOException occurred while "
                    + "sending group data to server: "
                    + ex.getMessage());
        }
    }

    public void processNotification(Notification notice) {
        if(notice.getNotice() instanceof Group group) {
            int option = JOptionPane.showConfirmDialog(wn, "You've been invited to group '"
                    + group.getName() + "' by " + notice.getSender()
                    + ".\nWould you like to join?", "Invite Notice", JOptionPane.YES_NO_OPTION);
            if(option == JOptionPane.YES_OPTION) {
                wn.addNewGroup(group);
                try {
                    out.writeObject("accepted," + group.getID());
                    out.flush();
                } catch(IOException e) {
                    System.out.println("Error sending accepted notice back "
                            + "to Sever");
                }
            }
        }
    }

    public void close() {
        if(!serverConnection.isClosed()) {
            try {
                out.writeObject("close");
                serverConnection.close();
                in.close();
                out.close();
                wn.dispose();
            } catch(SocketException e) {
                System.out.println("Socket exception when closing client-to-server"
                        + " socket.");
            } catch(IOException e) {
                System.out.println("IOException occurred when closing "
                        + "client-to-server connection");
            }
        }
    }

    @Override
    public void run() {
        while(serverConnection != null && !serverConnection.isClosed()) {
            try {
                Object obj = in.readObject();
                System.out.println("Received: " + obj.getClass());
                if(obj instanceof String msg) {
                    switch(msg) {
                        case "close":
                            close();
                            break;
                        case "login failed":
                            JOptionPane.showMessageDialog(wn,
                                    "Incorrect email/password.");
                            break;
                        default:
                            JOptionPane.showMessageDialog(wn, msg);
                            break;
                    }
                } else if(obj instanceof User logInuser) {
                    System.out.println("You're logged in!");
                    this.user = logInuser;
                    wn.loadDashBoard();
                } else if(obj instanceof Notification notice) {
                    processNotification(notice);
                } else if(obj instanceof Stack notices) {
                    while(!notices.empty()) {
                        processNotification((Notification) notices.pop());
                    }
                } else if(obj instanceof Group updatedGroup) {
                    System.out.println("Updating group");
                    ArrayList<Group> groups = user.getGroups();
                    int arrayLen = groups.size();
                    for(int i = 0; i < arrayLen; i++) {
                        if(groups.get(i).getID().equals(updatedGroup.getID())) {
                            System.out.println("Updated group: " + updatedGroup.getID());
                            groups.set(i, updatedGroup);
                        }
                    }
                }
            } catch(IOException | ClassNotFoundException ex) { }
        }
    }
}