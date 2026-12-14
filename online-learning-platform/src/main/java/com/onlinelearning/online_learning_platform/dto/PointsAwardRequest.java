
package com.onlinelearning.online_learning_platform.dto;

import java.time.LocalDate;

public class PointsAwardRequest {

    private String studentName;
    private String courseName;
    private int points;
    private LocalDate dateAwarded;

    public PointsAwardRequest() {
    }

    public PointsAwardRequest(String studentName, String courseName,
                              int points, LocalDate dateAwarded) {
        this.studentName = studentName;
        this.courseName = courseName;
        this.points = points;
        this.dateAwarded = dateAwarded;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public LocalDate getDateAwarded() {
        return dateAwarded;
    }

    public void setDateAwarded(LocalDate dateAwarded) {
        this.dateAwarded = dateAwarded;
    }
}
