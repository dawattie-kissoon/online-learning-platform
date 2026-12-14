

package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.dto.AssignmentForm;
import com.onlinelearning.online_learning_platform.model.Assignment;
import com.onlinelearning.online_learning_platform.model.Course;
import com.onlinelearning.online_learning_platform.repository.AssignmentRepository;
import com.onlinelearning.online_learning_platform.repository.CourseRepository;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/assignments")
public class AdminAssignmentController {

    private final AssignmentRepository assignmentRepository;
    private final CourseRepository courseRepository;

    public AdminAssignmentController(
            AssignmentRepository assignmentRepository,
            CourseRepository courseRepository) {

        this.assignmentRepository = assignmentRepository;
        this.courseRepository = courseRepository;
    }

    // Display the assignment creation form
    @GetMapping("/new")
    public String showAssignmentForm(Model model) {

        model.addAttribute("assignmentForm", new AssignmentForm());
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("activePage", "assignments");

        return "admin/create-assignment";
    }

    // Save the new assignment
    @PostMapping
    public String createAssignment(
            @Valid @ModelAttribute("assignmentForm")
            AssignmentForm assignmentForm,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("courses", courseRepository.findAll());
            model.addAttribute("activePage", "assignments");

            return "admin/create-assignment";
        }

        Course course = courseRepository.findById(
                assignmentForm.getCourseId()
        ).orElseThrow(() ->
                new RuntimeException("Course not found"));

        Assignment assignment = new Assignment();

        assignment.setTitle(assignmentForm.getTitle());
        assignment.setDescription(assignmentForm.getDescription());
        assignment.setDueDate(assignmentForm.getDueDate());
        assignment.setCourse(course);

        assignmentRepository.save(assignment);

        return "redirect:/admin/assignments/new?success=true";
    }
}
