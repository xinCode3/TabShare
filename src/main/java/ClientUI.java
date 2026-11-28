import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

public class ClientUI extends JFrame
        implements ActionListener, MouseListener,WindowListener {

    private static final int WIDTH = 600;
    private static final int HEIGHT = 600;

    // Theme colors
    private static final Color BG_COLOR = new Color(245, 247, 250);
    private static final Color PRIMARY = new Color(74, 144, 226);

    // Card system
    private JPanel mainPanel = new JPanel();
    private CardLayout cardLayout = new CardLayout();

    private static final String LOGIN = "LOGIN";
    private static final String SIGNUP = "SIGNUP";
    private static final String DASHBOARD = "DASHBOARD";

    // Title
    private JLabel titleLabel = new JLabel("TabShare");
    private JLabel subtitleLabel = new JLabel("Split bills. Share expenses. Stay even.");

    // Login components
    private JLabel emailLabelLogin = new JLabel("Email:");
    private JLabel pswdLabelLogin = new JLabel("Password:");
    private JTextField emailTFLogin = new JTextField(15);
    private JPasswordField pswdTFLogin = new JPasswordField(15);
    private JButton loginBt = new JButton("Login");
    private JButton signupBt = new JButton("Sign up");

    // Signup components
    private JLabel emailLabelSignup = new JLabel("Email:");
    private JLabel pswdLabelSignup = new JLabel("Password:");
    private JTextField emailTFSignup = new JTextField(15);
    private JPasswordField pswdTFSignup = new JPasswordField(15);
    private JButton createBt = new JButton("Create Account");
    private JButton backBt = new JButton("Back");

    // Dashboard
    private JButton createGroupBt = new JButton("New Group");
    private JButton addUserBt = new JButton("Invite User");
    private JButton logOutBt = new JButton("Logout");

    private JPanel logPane = new JPanel();
    private JPanel signPane = new JPanel();
    private JPanel dashboardPanel = new JPanel(new BorderLayout());
    private JPanel groupInvitePanel = new JPanel(new GridBagLayout());
    JTextField groupNameInviteTf = new JTextField();
    JTextField userEmailInviteTf = new JTextField();


    private JToolBar toolbar = new JToolBar();
    private GroupPane groupPane = new GroupPane(this);
    private JPanel contentPanel = new JPanel();
    private JLabel welcomeLabel = new JLabel();

    private Client client;
    private ArrayList<Group> groupTests = new ArrayList<>();

    public ClientUI() {
        super("Tab Share");
        setSize(WIDTH, HEIGHT);
        setResizable(false);
        makeToolBar();
        makeLogPane();
        makeSignupPane();
        makeInvitePanel();
        mainPanel.setLayout(cardLayout);

        mainPanel.add(centerPanel(logPane), LOGIN);
        mainPanel.add(centerPanel(signPane), SIGNUP);

        add(mainPanel, BorderLayout.CENTER);

        cardLayout.show(mainPanel, LOGIN);

        // Listeners
        loginBt.addActionListener(this);
        signupBt.addActionListener(this);
        createBt.addActionListener(this);
        backBt.addActionListener(this);
        createGroupBt.addActionListener(this);
        addUserBt.addActionListener(this);
        logOutBt.addActionListener(this);

        addWindowListener(this);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        // UX polish
        emailTFLogin.requestFocusInWindow();
        getRootPane().setDefaultButton(loginBt);

        client = new Client(this);
        new Thread(client).start();
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        if (primary) {
            button.setBackground(PRIMARY);
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        }
    }

    private void makeToolBar() {
        toolbar.add(createGroupBt);
        toolbar.add(addUserBt);
        toolbar.add(logOutBt);
    }

    private void makeLogPane() {
        logPane.setLayout(new GridBagLayout());
        logPane.setBackground(BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);

        styleButton(loginBt, true);
        styleButton(signupBt, false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        logPane.add(titleLabel, gbc);

        gbc.gridy = 1;
        logPane.add(subtitleLabel, gbc);

        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        logPane.add(emailLabelLogin, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        logPane.add(emailTFLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        logPane.add(pswdLabelLogin, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        logPane.add(pswdTFLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        logPane.add(loginBt, gbc);

        gbc.gridy = 5;
        logPane.add(signupBt, gbc);
    }

    private void makeSignupPane() {
        signPane.setLayout(new GridBagLayout());
        signPane.setBackground(BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        styleButton(createBt, true);
        styleButton(backBt, false);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        signPane.add(emailLabelSignup, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        signPane.add(emailTFSignup, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        signPane.add(pswdLabelSignup, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        signPane.add(pswdTFSignup, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        signPane.add(createBt, gbc);

        gbc.gridy = 3;
        signPane.add(backBt, gbc);
    }

    public void makeInvitePanel() {
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(5, 5, 5, 5); // padding
        gbc.anchor = GridBagConstraints.WEST;

        // Row 1 - Group Name label
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        groupInvitePanel.add(new JLabel("Group Name:"), gbc);

        // Row 1 - Group Name field
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        groupInvitePanel.add(groupNameInviteTf, gbc);

        // Row 2 - User Email label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        groupInvitePanel.add(new JLabel("User Email:"), gbc);

        // Row 2 - User Email field
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        groupInvitePanel.add(userEmailInviteTf, gbc);
    }

    private JPanel centerPanel(JPanel panel) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_COLOR);
        wrapper.add(panel);
        return wrapper;
    }

    public void loadDashBoard() {
        clearLoginData();

        contentPanel.setPreferredSize(new Dimension(400, 600));
        contentPanel.setBackground(Color.WHITE);

        dashboardPanel.removeAll();

        //welcomeLabel.setText("Welcome, " + client.user.getEmail());
        //welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        //welcomeLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        groupPane.makeLabels(client.user.getGroups());

        /*if (groupTests.isEmpty()) {
            JLabel emptyLabel = new JLabel("No groups yet. Create one to get started.");
            emptyLabel.setForeground(Color.GRAY);
            groupPane.add(emptyLabel);
        }*/

        dashboardPanel.add(toolbar, BorderLayout.NORTH);
        dashboardPanel.add(welcomeLabel, BorderLayout.CENTER);
        dashboardPanel.add(contentPanel, BorderLayout.EAST);
        dashboardPanel.add(groupPane, BorderLayout.WEST);

        if (dashboardPanel.getParent() == null) {
            mainPanel.add(dashboardPanel, DASHBOARD);
        }

        cardLayout.show(mainPanel, DASHBOARD);

        revalidate();
        repaint();
    }

    public void clearLoginData() {
        emailTFLogin.setText("");
        pswdTFLogin.setText("");
    }

    public void clearSignupData() {
        emailTFSignup.setText("");
        pswdTFSignup.setText("");
    }

    public void addNewGroup(Group group) {
        client.user.addGroup(group);
        group.addUser(client.user);
        groupPane.addLabel(group);
        revalidate();
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object obj = e.getSource();
        if (obj instanceof JButton button) {
            switch (button.getText()) {
                case "Login": {
                    String email = emailTFLogin.getText();
                    String pswd = String.valueOf(pswdTFLogin.getPassword());

                    if (email.isBlank() || pswd.isBlank()) {
                        JOptionPane.showMessageDialog(this, "Field(s) missing.");
                        return;
                    }

                    client.login(email, pswd);
                    break;
                }
                case "Sign up": {
                    clearLoginData();
                    cardLayout.show(mainPanel, SIGNUP);
                    break;
                }
                case "Create Account": {
                    String email = emailTFSignup.getText();
                    String pswd = String.valueOf(pswdTFSignup.getPassword());

                    if (email.isBlank() || pswd.isBlank()) {
                        JOptionPane.showMessageDialog(this, "Field(s) missing.");
                        return;
                    }

                    client.signup(email, pswd);
                    clearSignupData();
                    cardLayout.show(mainPanel, LOGIN);
                    break;
                }
                case "Back": {
                    clearSignupData();
                    cardLayout.show(mainPanel, LOGIN);
                    break;
                }
                case "New Group": {
                    String input = JOptionPane.showInputDialog(
                            this,
                            "Enter a name for your new group:",
                            "Create Group",
                            JOptionPane.PLAIN_MESSAGE
                    );

                    if (input == null || input.isBlank()) {
                        return;
                    }
                    for(Group group : client.user.getGroups()) {
                        if(group.getName().equals(input)) {
                            JOptionPane.showMessageDialog(this,
                                    "Group with this name already exists.",
                                    "Warning", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                    Group group = new Group(client.user, input);
                    groupPane.addLabel(group);
                    client.user.addGroup(group);
                    client.sendGroup(group);

                    revalidate();
                    repaint();
                    break;
                }
                case "Invite User": {
                    int result = JOptionPane.showConfirmDialog(
                            this,
                            groupInvitePanel,
                            "Enter Details",
                            JOptionPane.OK_CANCEL_OPTION,
                            JOptionPane.PLAIN_MESSAGE
                    );
                    if (result == JOptionPane.OK_OPTION) {
                        String groupName = groupNameInviteTf.getText();
                        String InvitedUserEmail = userEmailInviteTf.getText();
                        groupNameInviteTf.setText("");
                        userEmailInviteTf.setText("");
                        if(groupName.isBlank() || InvitedUserEmail.isBlank()) {
                            JOptionPane.showMessageDialog(this, "Field(s) missing.",
                                    "Warning", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        if(InvitedUserEmail.equals(client.user.getEmail())) {
                            JOptionPane.showMessageDialog(this,
                                    "You cannot invite yourself to your group.",
                                    "Warning", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        Group group = null;
                        for(Group g : client.user.getGroups()) {
                            if(g.getName().equals(groupName)) {
                                group = g;
                                for(User user : group.getUsers()) {
                                    if(user.getEmail().equals(InvitedUserEmail)) {
                                        JOptionPane.showMessageDialog(this,
                                                "This user is already in the group.",
                                                "Warning", JOptionPane.WARNING_MESSAGE);
                                        return;
                                    }
                                }
                                break;
                            }
                        }
                        if(group == null) {
                            JOptionPane.showMessageDialog(this, "Group name does not "
                                    + "exist in your tabs.");
                            return;
                        }
                        client.inviteUser(client.user.getEmail(), group.getID(), InvitedUserEmail);
                    } else { groupNameInviteTf.setText(""); userEmailInviteTf.setText(""); }
                    break;
                }
                case "Logout": {
                    groupPane.groupLabels.clear();
                    groupPane.groupPanel.removeAll();
                    client.logout();
                    cardLayout.show(mainPanel, LOGIN);
                    break;
                }
            }
        }
    }

    @Override
    public void windowOpened(WindowEvent e) {}

    @Override
    public void windowClosing(WindowEvent e) {
        client.close();
        System.out.println("You've safely logged off");
    }

    @Override
    public void windowClosed(WindowEvent e) {}

    @Override
    public void windowIconified(WindowEvent e) {}

    @Override
    public void windowDeiconified(WindowEvent e) {}

    @Override
    public void windowActivated(WindowEvent e) {}

    @Override
    public void windowDeactivated(WindowEvent e) {}

    public static void main(String[] args) {
        new ClientUI();
    }

    @Override
    public void mouseClicked(MouseEvent mouseEvent) {
        if(mouseEvent.getSource() instanceof JLabel label) {
            contentPanel.setBackground(label.getBackground());
        }
    }

    @Override
    public void mousePressed(MouseEvent mouseEvent) {

    }

    @Override
    public void mouseReleased(MouseEvent mouseEvent) {

    }

    @Override
    public void mouseEntered(MouseEvent mouseEvent) {
        if(mouseEvent.getSource() instanceof JLabel label) {
            label.setBackground(new Color(75, 249, 255, 255));
        }

    }

    @Override
    public void mouseExited(MouseEvent mouseEvent) {
        if(mouseEvent.getSource() instanceof JLabel label) {
            label.setBackground(new Color(0, 230, 230, 255));
        }
    }
}