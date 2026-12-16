package view;

import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import model.CurrentUser;

public class MainMenu extends JFrame {

    private final JButton btnSubjects = new JButton("Subjects");
    private final JButton btnStudySchedule = new JButton("Study Schedule");
    private final JButton btnAssignments = new JButton("Assignments");
    private final JButton btnBurnout = new JButton("Burnout Dashboard");
    private final JButton btnProductivity = new JButton("Productivity History");
    private final JButton btnLogout = new JButton("Logout");

    public MainMenu() {

        setTitle("Smart Study Planner - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel lblTitle = new JLabel("Main Menu", SwingConstants.CENTER);
        lblTitle.setFont(lblTitle.getFont().deriveFont(20f));

        panel.add(lblTitle);
        panel.add(btnSubjects);
        panel.add(btnStudySchedule);
        panel.add(btnAssignments);
        panel.add(btnBurnout);
        panel.add(btnProductivity);
        panel.add(btnLogout);

        add(panel);

        // Each member replaces their own "coming soon" line with their view,
        // for example: new SubjectView().setVisible(true);
        btnSubjects.addActionListener(e -> {
            new SubjectView().setVisible(true);
            dispose();
        });
        btnStudySchedule.addActionListener(e -> {
            new StudyScheduleView().setVisible(true);
        });

        btnAssignments.addActionListener(e -> {
            new AssignmentView().setVisible(true);
        });
        btnBurnout.addActionListener(e -> comingSoon("Burnout Dashboard"));
        btnProductivity.addActionListener(e -> comingSoon("Productivity History"));

        btnLogout.addActionListener(e -> logout());
    }

    private void comingSoon(String pageName) {
        JOptionPane.showMessageDialog(this,
                pageName + " page is coming soon.");
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log out?",
                "Logout", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            CurrentUser.clear();
            new LoginView().setVisible(true);
            dispose();
        }
    }
}