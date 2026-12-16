package model;

public class Subject {

    private int subjectId;
    private int userId;
    private String subjectCode;
    private String subjectName;
    private int creditHour;
    private boolean isDeleted;

    public Subject() {
    }

    public Subject(int userId, String subjectCode,
                   String subjectName, int creditHour) {
        this.userId = userId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.creditHour = creditHour;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getCreditHour() {
        return creditHour;
    }

    public void setCreditHour(int creditHour) {
        this.creditHour = creditHour;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean isDeleted) {
        this.isDeleted = isDeleted;
    }
}