import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.*;
import javax.swing.*;

public class GroupPane extends JScrollPane {

    ArrayList<JLabel> groupLabels;
    JPanel groupPanel;
    ClientUI wn;

    GroupPane(ClientUI wn) {
        super();
        this.wn = wn;
        this.setPreferredSize(new Dimension(200, 600));
        groupLabels = new ArrayList();
        groupPanel = new JPanel();
        groupPanel.setLayout(new BoxLayout(groupPanel, BoxLayout.Y_AXIS));
        setViewportView(groupPanel);
    }

    public void makeLabels(ArrayList<Group> groups) {
        for(Group group : groups) addLabel(group);
    }

    public void addLabel(Group group) {
        Random rand = new Random();
        JLabel label = new JLabel();
        label.addMouseListener(wn);
        label.setOpaque(true);
        label.setBackground(new Color(0, 230, 230, 255));

        label.setPreferredSize(new Dimension(183, 40));
        label.setMaximumSize(new Dimension(183, 40));
        label.setBorder(BorderFactory.createLineBorder(Color.black, 2));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        label.setText("<html>"
                + "  " + group.getName() + "<br>"
                + "  " + group.getID() + "</html>");

        this.groupLabels.add(label);
        this.groupPanel.add(label);
        this.groupPanel.add(Box.createVerticalStrut(10));
    }
}