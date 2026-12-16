package model;

import java.time.*;

public class StudySession {
    private final int sessionId, subjectId;
    private final LocalDate studyDate;
    private final LocalTime startTime, endTime;
    private final String description;
    private String subjectName = "";

    public StudySession(int sessionId, int subjectId, LocalDate studyDate,
                        LocalTime startTime, LocalTime endTime, String description) {
        this.sessionId = sessionId;
        this.subjectId = subjectId;
        this.studyDate = studyDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.description = description;
    }

    public int getSessionId() { return sessionId; }
    public int getSubjectId() { return subjectId; }
    public LocalDate getStudyDate() { return studyDate; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }
    public String getDescription() { return description; }
    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String name) { subjectName = name; }
}