
package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.model.Course;
import com.onlinelearning.online_learning_platform.model.Schedule;
import com.onlinelearning.online_learning_platform.model.Message;

import com.onlinelearning.online_learning_platform.repository.CourseRepository;
import com.onlinelearning.online_learning_platform.repository.ScheduleRepository;
import com.onlinelearning.online_learning_platform.repository.MessageRepository;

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

import org.springframework.security.core.Authentication;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Controller
public class CourseController {

    private final CourseRepository courseRepository;
    private final ScheduleRepository scheduleRepository;
    private final MessageRepository messageRepository;

    // Constructor injects all required repositories.
    public CourseController(
            CourseRepository courseRepository,
            ScheduleRepository scheduleRepository,
            MessageRepository messageRepository) {

        this.courseRepository = courseRepository;
        this.scheduleRepository = scheduleRepository;
        this.messageRepository = messageRepository;
    }

    // ---------------- DASHBOARD ----------------

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("activePage", "dashboard");

        return "dashboard";
    }

    // ---------------- COURSES ----------------

    // Display courses with searching, filtering, sorting and pagination.
    @GetMapping("/courses")
    public String courses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            Model model) {

        // Only allow sorting by approved course fields.
        if (!Set.of("title", "duration").contains(sortBy)) {
            sortBy = "title";
        }

        if (!Set.of("asc", "desc").contains(direction.toLowerCase())) {
            direction = "asc";
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(
                Math.max(page, 0), 5, sort);

        // Build search and filtering conditions.
        Specification<Course> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Filter by category.
            if (category != null && !category.isBlank()) {
                predicates.add(
                        cb.equal(root.get("category"), category));
            }

            // Filter by difficulty.
            if (difficulty != null && !difficulty.isBlank()) {
                predicates.add(
                        cb.equal(root.get("difficulty"), difficulty));
            }

            // Search course titles without case sensitivity.
            if (search != null && !search.isBlank()) {
                predicates.add(
                        cb.like(
                                cb.lower(root.get("title")),
                                "%" + search.trim().toLowerCase() + "%"
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // Retrieve matching courses from the database.
        Page<Course> coursePage =
                courseRepository.findAll(specification, pageable);

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("coursePage", coursePage);
        model.addAttribute("category", category);
        model.addAttribute("difficulty", difficulty);
        model.addAttribute("search", search);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        model.addAttribute("activePage", "courses");

        return "courses";
    }

    // Display the create course form.
    @GetMapping("/courses/new")
    public String showCourseForm(Model model) {

        model.addAttribute("course", new Course());
        model.addAttribute("activePage", "courses");

        return "create-course";
    }

    // Save a new course after validating the submitted information.
    @PostMapping("/courses/new")
    public String saveCourse(
            @Valid @ModelAttribute("course") Course course,
            BindingResult result,
            Model model) {

        // Check that the selected category is valid.
        if (course.getCategory() == null ||
                !Set.of("Programming", "Design", "Business", "Technology")
                        .contains(course.getCategory())) {

            result.rejectValue(
                    "category",
                    "invalid.category",
                    "Please select a valid category.");
        }

        // Check that the selected difficulty is valid.
        if (course.getDifficulty() == null ||
                !Set.of("Beginner", "Intermediate", "Advanced")
                        .contains(course.getDifficulty())) {

            result.rejectValue(
                    "difficulty",
                    "invalid.difficulty",
                    "Please select a valid difficulty.");
        }

        if (result.hasErrors()) {

            model.addAttribute("activePage", "courses");

            return "create-course";
        }

        Course savedCourse = courseRepository.save(course);

        return "redirect:/courses/" + savedCourse.getId();
    }

    // Display saved course details.
    @GetMapping("/courses/{id}")
    public String courseDetails(
            @PathVariable Long id,
            Model model) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        model.addAttribute("course", course);
        model.addAttribute("activePage", "courses");

        return "course-details";
    }

    // ---------------- SCHEDULE ----------------

    // Display saved schedule activities.
    @GetMapping("/schedule")
    public String schedule(Model model) {

        model.addAttribute("schedule", new Schedule());

        model.addAttribute(
                "activities",
                scheduleRepository.findAll(
                        Sort.by(Sort.Direction.ASC, "activityDateTime"))
        );

        model.addAttribute("activePage", "schedule");

        return "schedule";
    }

    // Save a new schedule activity.
    @PostMapping("/schedule")
    public String saveSchedule(
            @Valid @ModelAttribute("schedule") Schedule schedule,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {

            // Reload saved activities if validation fails.
            model.addAttribute(
                    "activities",
                    scheduleRepository.findAll(
                            Sort.by(Sort.Direction.ASC, "activityDateTime"))
            );

            model.addAttribute("activePage", "schedule");

            return "schedule";
        }

        scheduleRepository.save(schedule);

        return "redirect:/schedule";
    }

    // Delete a schedule activity.
    @PostMapping("/schedule/{id}/delete")
    public String deleteSchedule(@PathVariable Long id) {

        scheduleRepository.deleteById(id);

        return "redirect:/schedule";
    }

    // ---------------- MESSAGES ----------------

    // Display sent and received messages.
    @GetMapping("/messages")
    public String messages(
            Model model,
            Authentication authentication) {

        String email = authentication.getName();

        // Create an empty message object for the compose form.
        model.addAttribute("message", new Message());

        // Retrieve messages sent by the logged-in user.
        model.addAttribute(
                "sentMessages",
                messageRepository.findBySenderEmailOrderBySentAtDesc(email)
        );

        // Retrieve messages received by the logged-in user.
        model.addAttribute(
                "receivedMessages",
                messageRepository.findByRecipientEmailOrderBySentAtDesc(email)
        );

        model.addAttribute("activePage", "messages");

        return "messages";
    }

    // Send a message.
    @PostMapping("/messages")
    public String sendMessage(
            @Valid @ModelAttribute("message") Message message,
            BindingResult result,
            Model model,
            Authentication authentication) {

        String email = authentication.getName();

        // Automatically identify the sender.
        message.setSenderEmail(email);

        if (result.hasErrors()) {

            // Reload messages if validation fails.
            model.addAttribute(
                    "sentMessages",
                    messageRepository.findBySenderEmailOrderBySentAtDesc(email)
            );

            model.addAttribute(
                    "receivedMessages",
                    messageRepository.findByRecipientEmailOrderBySentAtDesc(email)
            );

            model.addAttribute("activePage", "messages");

            return "messages";
        }

        messageRepository.save(message);

        return "redirect:/messages";
    }

    // ---------------- NOTIFICATIONS ----------------

    @GetMapping("/notifications")
    public String notifications(Model model) {

        model.addAttribute("activePage", "notifications");

        return "notifications";
    }

}
