package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Assignment {
    private final int assignmentId, subjectId;
    private final String title, description, status;
    private final LocalDate dueDate;
    private String subjectName = "";
    private double estimatedHours;

    public Assignment(int assignmentId, int subjectId, String title,
                      String description, LocalDate dueDate, String status) {
        this.assignmentId = assignmentId;
        this.subjectId = subjectId;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
    }

    public long getRemainingDays() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    public String getPriority() {
        if ("Completed".equalsIgnoreCase(status)) return "Completed";
        long days = getRemainingDays();
        if (days <= 2) return "High";   // includes overdue
        if (days <= 5) return "Medium";
        return "Low";
    }

    public double getEstimatedHours() { return estimatedHours; }
    public void setEstimatedHours(double hours) { estimatedHours = hours; }
    public int getAssignmentId() { return assignmentId; }
    public int getSubjectId() { return subjectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String name) { subjectName = name; }
}