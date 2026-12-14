
package com.onlinelearning.points.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "points_records")
public class PointsRecord {

    // Unique ID for each points record
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Student receiving the points
    @NotBlank(message = "Student name is required")
    private String studentName;

    // Course the student completed
    @NotBlank(message = "Course name is required")
    private String courseName;

    // Number of points awarded
    @Min(value = 1, message = "Points must be at least 1")
    private int points;

    // Date the points were awarded
    @NotNull(message = "Award date is required")
    private LocalDate dateAwarded;

    // Empty constructor required by JPA
    public PointsRecord() {
    }

    // Constructor for creating a points record
    public PointsRecord(String studentName, String courseName,
                        int points, LocalDate dateAwarded) {
        this.studentName = studentName;
        this.courseName = courseName;
        this.points = points;
        this.dateAwarded = dateAwarded;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
