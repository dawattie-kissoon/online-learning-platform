
package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.model.Course;
import com.onlinelearning.online_learning_platform.repository.CourseRepository;

import jakarta.validation.Valid;
import jakarta.persistence.criteria.Predicate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Controller
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    // Dashboard
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }

    // Display courses with filtering, sorting and pagination
    @GetMapping("/courses")
    public String courses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        if (!Set.of("title", "duration").contains(sortBy)) {
            sortBy = "title";
        }

        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(Math.max(page, 0), 5, sort);

        Specification<Course> specification = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            if (difficulty != null && !difficulty.isBlank()) {
                predicates.add(cb.equal(root.get("difficulty"), difficulty));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Course> coursePage =
                courseRepository.findAll(specification, pageable);

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("coursePage", coursePage);
        model.addAttribute("category", category);
        model.addAttribute("difficulty", difficulty);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("activePage", "courses");

        return "courses";
    }

    // Show create course form
    @GetMapping("/courses/new")
    public String showCourseForm(Model model) {
        model.addAttribute("course", new Course());
        model.addAttribute("activePage", "courses");
        return "create-course";
    }

    // Save a new course
    @PostMapping("/courses/new")
    public String saveCourse(
            @Valid @ModelAttribute("course") Course course,
            BindingResult result,
            Model model) {

        if (!Set.of("Programming", "Design", "Business", "Technology")
                .contains(course.getCategory())) {
            result.rejectValue("category", "invalid.category",
                    "Please select a valid category.");
        }

        if (!Set.of("Beginner", "Intermediate", "Advanced")
                .contains(course.getDifficulty())) {
            result.rejectValue("difficulty", "invalid.difficulty",
                    "Please select a valid difficulty.");
        }

        if (result.hasErrors()) {
            model.addAttribute("activePage", "courses");
            return "create-course";
        }

        Course savedCourse = courseRepository.save(course);

        return "redirect:/courses/" + savedCourse.getId();
    }

    // Show saved course details
    @GetMapping("/courses/{id}")
    public String courseDetails(@PathVariable Long id, Model model) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        model.addAttribute("course", course);
        model.addAttribute("activePage", "courses");

        return "course-details";
    }

    // Schedule page
    @GetMapping("/schedule")
    public String schedule(Model model) {
        model.addAttribute("activePage", "schedule");
        return "schedule";
    }

    // Notifications page
    @GetMapping("/notifications")
    public String notifications(Model model) {
        model.addAttribute("activePage", "notifications");
        return "notifications";
    }

    // Messages page
    @GetMapping("/messages")
    public String messages(Model model) {
        model.addAttribute("activePage", "messages");
        return "messages";
    }

    // Settings page
    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("activePage", "settings");
        return "settings";
    }

    // Log out link
    @GetMapping("/logout")
    public String logout() {
        return "redirect:/";
    }
}
