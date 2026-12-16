package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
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
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import controller.StudyScheduleCtrl;
import model.StudySession;

public class StudyScheduleView extends JFrame {
    private final StudyScheduleCtrl ctrl = new StudyScheduleCtrl();
    private Map<String, Integer> subjects = new LinkedHashMap<>();
    private List<StudySession> rows = new ArrayList<>();

    private final JComboBox<String> cboSubject = new JComboBox<>();
    private final JTextField txtDate = new JTextField();
    private final JTextField txtStart = new JTextField();
    private final JTextField txtEnd = new JTextField();
    private final JTextField txtDesc = new JTextField();
    private final JTextField txtSearch = new JTextField(20);
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Subject", "Date", "Start", "End", "Description"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private interface Task { void run() throws Exception; }

    public StudyScheduleView() {
        super("Study Schedule");
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Subject:")); form.add(cboSubject);
        form.add(new JLabel("Study Date (yyyy-MM-dd):")); form.add(txtDate);
        form.add(new JLabel("Start Time (HH:mm):")); form.add(txtStart);
        form.add(new JLabel("End Time (HH:mm):")); form.add(txtEnd);
        form.add(new JLabel("Description:")); form.add(txtDesc);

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
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> run(() -> { ctrl.add(readForm(0)); load(""); clear(); }));
        btnUpdate.addActionListener(e -> run(() -> {
            ctrl.update(readForm(selected().getSessionId())); load(""); clear();
        }));
        btnDelete.addActionListener(e -> run(() -> {
            int id = selected().getSessionId();
            if (JOptionPane.showConfirmDialog(this, "Delete this session?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                ctrl.softDelete(id); load(""); clear();
            }
        }));
        btnSearch.addActionListener(e -> run(() -> load(txtSearch.getText().trim())));
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        setSize(800, 550);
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

    private StudySession readForm(int id) {
        if (cboSubject.getSelectedItem() == null)
            throw new IllegalArgumentException("Please select a subject.");
        LocalDate date;
        LocalTime start, end;
        try {
            date = LocalDate.parse(txtDate.getText().trim());
            start = LocalTime.parse(txtStart.getText().trim());
            end = LocalTime.parse(txtEnd.getText().trim());
        } catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException("Use yyyy-MM-dd for date and HH:mm for time.");
        }
        if (!end.isAfter(start))
            throw new IllegalArgumentException("End time must be after start time.");
        return new StudySession(id, subjects.get((String) cboSubject.getSelectedItem()),
                date, start, end, txtDesc.getText().trim());
    }

    private StudySession selected() {
        int r = table.getSelectedRow();
        if (r < 0) throw new IllegalArgumentException("Please select a row first.");
        return rows.get(r);
    }

    private void load(String keyword) throws Exception {
        rows = ctrl.search(keyword);
        model.setRowCount(0);
        for (StudySession s : rows)
            model.addRow(new Object[]{s.getSessionId(), s.getSubjectName(), s.getStudyDate(),
                s.getStartTime(), s.getEndTime(), s.getDescription()});
    }

    private void fillForm() {
        int r = table.getSelectedRow();
        if (r < 0) return;
        StudySession s = rows.get(r);
        cboSubject.setSelectedItem(s.getSubjectName());
        txtDate.setText(s.getStudyDate().toString());
        txtStart.setText(s.getStartTime().toString());
        txtEnd.setText(s.getEndTime().toString());
        txtDesc.setText(s.getDescription());
    }

    private void clear() {
        for (JTextField f : new JTextField[]{txtDate, txtStart, txtEnd, txtDesc}) f.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudyScheduleView().setVisible(true));
    }
}
