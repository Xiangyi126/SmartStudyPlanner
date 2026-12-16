
package view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controller.SubjectCtrl;
import model.Subject;

public class SubjectView extends JFrame {

    private JTextField txtCode;
    private JTextField txtName;
    private JTextField txtCredit;
    private JTextField txtSearch;

    private JTable table;
    private DefaultTableModel tableModel;

    private SubjectCtrl subjectCtrl = new SubjectCtrl();

    private int selectedSubjectId = -1;

    public SubjectView() {

        setTitle("Smart Study Planner - Subject Management");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Title
        JLabel lblTitle = new JLabel(
                "Subject Management", SwingConstants.CENTER);
        lblTitle.setFont(lblTitle.getFont().deriveFont(22f));

        mainPanel.add(lblTitle, BorderLayout.NORTH);

        // Input fields
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        inputPanel.add(new JLabel("Subject Code:"));
        txtCode = new JTextField();
        inputPanel.add(txtCode);

        inputPanel.add(new JLabel("Subject Name:"));
        txtName = new JTextField();
        inputPanel.add(txtName);

        inputPanel.add(new JLabel("Credit Hour:"));
        txtCredit = new JTextField();
        inputPanel.add(txtCredit);

        // Buttons
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);

        // Search
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));

        txtSearch = new JTextField();
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");

        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new FlowLayout());
        searchButtons.add(btnSearch);
        searchButtons.add(btnShowAll);

        searchPanel.add(searchButtons, BorderLayout.EAST);

        // Top section
        JPanel topPanel = new JPanel(new BorderLayout(5, 10));
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"ID", "Subject Code",
                        "Subject Name", "Credit Hour"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout(5, 10));
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Back button
        JButton btnBack = new JButton("Back to Main Menu");

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(btnBack);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Button actions
        btnAdd.addActionListener(e -> addSubject());
        btnUpdate.addActionListener(e -> updateSubject());
        btnDelete.addActionListener(e -> deleteSubject());
        btnClear.addActionListener(e -> clearFields());

        btnSearch.addActionListener(e -> searchSubject());
        btnShowAll.addActionListener(e -> loadSubjects());

        btnBack.addActionListener(e -> {
            new MainMenu().setVisible(true);
            dispose();
        });

        // Select a row from table
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();

                if (row >= 0) {
                    selectedSubjectId =
                            Integer.parseInt(
                                    tableModel.getValueAt(row, 0).toString());

                    txtCode.setText(
                            tableModel.getValueAt(row, 1).toString());

                    txtName.setText(
                            tableModel.getValueAt(row, 2).toString());

                    txtCredit.setText(
                            tableModel.getValueAt(row, 3).toString());
                }
            }
        });

        loadSubjects();
    }

    // Add subject
    private void addSubject() {

        if (!validateInput()) {
            return;
        }

        Subject subject = new Subject(
                0,
                txtCode.getText().trim(),
                txtName.getText().trim(),
                Integer.parseInt(txtCredit.getText().trim())
        );

        if (subjectCtrl.addSubject(subject)) {
            JOptionPane.showMessageDialog(
                    this, "Subject added successfully!");

            clearFields();
            loadSubjects();

        } else {
            JOptionPane.showMessageDialog(
                    this, "Unable to add subject. "
                    + "Please check the input or database connection.");
        }
    }

    // Update subject
    private void updateSubject() {

        if (selectedSubjectId == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a subject first.");
            return;
        }

        if (!validateInput()) {
            return;
        }

        Subject subject = new Subject(
                0,
                txtCode.getText().trim(),
                txtName.getText().trim(),
                Integer.parseInt(txtCredit.getText().trim())
        );

        subject.setSubjectId(selectedSubjectId);

        if (subjectCtrl.updateSubject(subject)) {
            JOptionPane.showMessageDialog(
                    this, "Subject updated successfully!");

            clearFields();
            loadSubjects();

        } else {
            JOptionPane.showMessageDialog(
                    this, "Failed to update subject.");
        }
    }

    // Soft delete subject
    private void deleteSubject() {

        if (selectedSubjectId == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a subject first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this subject?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {

            if (subjectCtrl.softDeleteSubject(selectedSubjectId)) {
                JOptionPane.showMessageDialog(
                        this, "Subject deleted successfully!");

                clearFields();
                loadSubjects();

            } else {
                JOptionPane.showMessageDialog(
                        this, "Failed to delete subject.");
            }
        }
    }

    // Search subject
    private void searchSubject() {

        String keyword = txtSearch.getText().trim();

        List<Subject> subjects =
                subjectCtrl.searchSubjects(keyword);

        displaySubjects(subjects);
    }

    // Load all subjects
    private void loadSubjects() {

        txtSearch.setText("");

        List<Subject> subjects =
                subjectCtrl.getAllSubjects();

        displaySubjects(subjects);
    }

    // Display subjects in table
    private void displaySubjects(List<Subject> subjects) {

    // Clear previous selection and input fields
    selectedSubjectId = -1;
    table.clearSelection();

    txtCode.setText("");
    txtName.setText("");
    txtCredit.setText("");

    // Clear existing table data
    tableModel.setRowCount(0);

    // Display search results
    for (Subject subject : subjects) {
        tableModel.addRow(new Object[]{
                subject.getSubjectId(),
                subject.getSubjectCode(),
                subject.getSubjectName(),
                subject.getCreditHour()
        });
    }
}

    // Validate input
    private boolean validateInput() {

    String code = txtCode.getText().trim();
    String name = txtName.getText().trim();
    String credit = txtCredit.getText().trim();

    // Check empty fields
    if (code.isEmpty() || name.isEmpty() || credit.isEmpty()) {
        JOptionPane.showMessageDialog(
                this, "Please fill in all fields.");
        return false;
    }

    // Check Subject Code length
    if (code.length() > 20) {
        JOptionPane.showMessageDialog(
                this, "Subject Code cannot exceed 20 characters.");
        return false;
    }

    // Check Subject Name length
    if (name.length() > 100) {
        JOptionPane.showMessageDialog(
                this, "Subject Name cannot exceed 100 characters.");
        return false;
    }

    // Check Credit Hour
    try {
        int creditHour = Integer.parseInt(credit);

        if (creditHour <= 0) {
            JOptionPane.showMessageDialog(
                    this, "Credit hour must be greater than 0.");
            return false;
        }

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(
                this, "Credit hour must be a valid number.");
        return false;
    }

    return true;
    }

    // Clear fields
    private void clearFields() {

        txtCode.setText("");
        txtName.setText("");
        txtCredit.setText("");

        selectedSubjectId = -1;
        table.clearSelection();
    }
}
