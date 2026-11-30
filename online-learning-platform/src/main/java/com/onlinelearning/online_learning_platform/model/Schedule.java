
package com.onlinelearning.online_learning_platform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
public class Schedule {

    // Automatically generated ID for each schedule activity.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Activity title is required.
    @NotBlank(message = "Activity title is required.")
    @Size(max = 100, message = "Title cannot exceed 100 characters.")
    private String title;

    // Description of the learning activity.
    @Size(max = 500, message = "Description cannot exceed 500 characters.")
    private String description;

    // Date and time when the activity will take place.
    @NotNull(message = "Please select a date and time.")
    @Future(message = "The activity must be scheduled for a future date.")
    private LocalDateTime activityDateTime;

    // Required empty constructor for JPA.
    public Schedule() {
    }

    // Getters and setters allow the application to access and update fields.
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getActivityDateTime() {
        return activityDateTime;
    }

    public void setActivityDateTime(LocalDateTime activityDateTime) {
        this.activityDateTime = activityDateTime;
    }
}
