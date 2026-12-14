
package com.onlinelearning.online_learning_platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AssignmentForm {

    @NotBlank(message = "Assignment title is required")
    @Size(max = 150)
    private String title;

    @NotBlank(message = "Assignment description is required")
    @Size(max = 1000)
    private String description;

    @NotNull(message = "Please select a due date")
    private LocalDate dueDate;

    @NotNull(message = "Please select a course")
    private Long courseId;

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

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
}
