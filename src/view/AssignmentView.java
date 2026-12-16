package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import controller.AssignmentCtrl;
import model.Assignment;

public class AssignmentView extends JFrame {
    private final AssignmentCtrl ctrl = new AssignmentCtrl();
    private Map<String, Integer> subjects = new LinkedHashMap<>();
    private List<Assignment> rows = new ArrayList<>();

    private final JTextField txtTitle = new JTextField();
    private final JComboBox<String> cboSubject = new JComboBox<>();
    private final JTextField txtDesc = new JTextField();
    private final JTextField txtDue = new JTextField();
    private final JComboBox<String> cboStatus =
        new JComboBox<>(new String[]{"Pending", "In Progress", "Completed"});
    private final JTextField txtHours = new JTextField();
    private final JTextField txtSearch = new JTextField(20);
    private final DefaultTableModel listModel =
        readOnly("ID", "Title", "Subject", "Description", "Due Date", "Status");
    private final DefaultTableModel priorityModel =
        readOnly("Title", "Due Date", "Remaining Days", "Priority");
    private final JTable table = new JTable(listModel);

    private interface Task { void run() throws Exception; }

    private static DefaultTableModel readOnly(String... columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public AssignmentView() {
        super("Assignment Management");
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Title:")); form.add(txtTitle);
        form.add(new JLabel("Subject:")); form.add(cboSubject);
        form.add(new JLabel("Description:")); form.add(txtDesc);
        form.add(new JLabel("Due Date (yyyy-MM-dd):")); form.add(txtDue);
        form.add(new JLabel("Status:")); form.add(cboStatus);
        form.add(new JLabel("Estimated Hours:")); form.add(txtHours);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnSearch = new JButton("Search");
        JPanel buttons = new JPanel();
        for (Component x : new Component[]{btnAdd, btnUpdate, btnDelete, txtSearch, btnSearch})
            buttons.add(x);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assignment List", new JScrollPane(table));
        tabs.addTab("Priority Display", new JScrollPane(new JTable(priorityModel)));
        add(tabs, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> run(() -> { ctrl.add(readForm(0)); load(""); clear(); }));
        btnUpdate.addActionListener(e -> run(() -> {
            ctrl.update(readForm(selected().getAssignmentId())); load(""); clear();
        }));
        btnDelete.addActionListener(e -> run(() -> {
            int id = selected().getAssignmentId();
            if (JOptionPane.showConfirmDialog(this, "Delete this assignment?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                ctrl.softDelete(id); load(""); clear();
            }
        }));
        btnSearch.addActionListener(e -> run(() -> load(txtSearch.getText().trim())));
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        setSize(850, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        run(() -> {
            subjects = ctrl.getSubjects();
            subjects.keySet().forEach(cboSubject::addItem);
            load("");
        });
    }

    private void run(Task t) {
        try { t.run(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private Assignment readForm(int id) {
        String title = txtTitle.getText().trim();
        if (title.isEmpty()) throw new IllegalArgumentException("Title is required.");
        if (cboSubject.getSelectedItem() == null)
            throw new IllegalArgumentException("Please select a subject.");
        LocalDate due;
        try { due = LocalDate.parse(txtDue.getText().trim()); }
        catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException("Due date must be yyyy-MM-dd.");
        }
        double hours;
        try { hours = Double.parseDouble(txtHours.getText().trim()); }
        catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Estimated hours must be a number.");
        }
        if (!(hours > 0 && hours <= 999.99))
            throw new IllegalArgumentException("Estimated hours must be between 0 and 999.99.");
        Assignment a = new Assignment(id, subjects.get((String) cboSubject.getSelectedItem()),
                title, txtDesc.getText().trim(), due, (String) cboStatus.getSelectedItem());
        a.setEstimatedHours(hours);
        return a;
    }

    private Assignment selected() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalArgumentException("Please select a row first.");
        return rows.get(r);
    }

    private void load(String keyword) throws Exception {
        rows = ctrl.search(keyword);
        listModel.setRowCount(0);
        priorityModel.setRowCount(0);
        for (Assignment a : rows) {
            listModel.addRow(new Object[]{a.getAssignmentId(), a.getTitle(),
                a.getSubjectName(), a.getDescription(), a.getDueDate(), a.getStatus()});
            long d = a.getRemainingDays();
            String remaining = "Completed".equals(a.getStatus()) ? "-"
                : d < 0 ? "Overdue by " + (-d) : String.valueOf(d);
            priorityModel.addRow(new Object[]{a.getTitle(), a.getDueDate(),
                remaining, a.getPriority()});
        }
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        Assignment a = rows.get(r);
        txtTitle.setText(a.getTitle());
        cboSubject.setSelectedItem(a.getSubjectName());
        txtDesc.setText(a.getDescription());
        txtDue.setText(a.getDueDate().toString());
        cboStatus.setSelectedItem(a.getStatus());
        txtHours.setText(String.valueOf(a.getEstimatedHours()));
    }

    private void clear() {
        for (JTextField f : new JTextField[]{txtTitle, txtDesc, txtDue, txtHours}) f.setText("");
        cboStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AssignmentView().setVisible(true));
    }
}