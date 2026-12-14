
package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.dto.PointsAwardRequest;
import com.onlinelearning.online_learning_platform.model.Course;
import com.onlinelearning.online_learning_platform.model.Schedule;
import com.onlinelearning.online_learning_platform.model.Message;
import com.onlinelearning.online_learning_platform.model.Notification;
import com.onlinelearning.online_learning_platform.model.User;
import com.onlinelearning.online_learning_platform.model.Enrollment;
import com.onlinelearning.online_learning_platform.model.Assignment;
import com.onlinelearning.online_learning_platform.model.Role;

import com.onlinelearning.online_learning_platform.repository.CourseRepository;
import com.onlinelearning.online_learning_platform.repository.ScheduleRepository;
import com.onlinelearning.online_learning_platform.repository.MessageRepository;
import com.onlinelearning.online_learning_platform.repository.UserRepository;
import com.onlinelearning.online_learning_platform.repository.NotificationRepository;
import com.onlinelearning.online_learning_platform.repository.EnrollmentRepository;
import com.onlinelearning.online_learning_platform.repository.AssignmentRepository;

import com.onlinelearning.online_learning_platform.service.PointsLeaderboardClientService;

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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Controller
public class CourseController {

    private final CourseRepository courseRepository;
    private final ScheduleRepository scheduleRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final PointsLeaderboardClientService pointsLeaderboardClientService;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentRepository assignmentRepository;

    public CourseController(
            CourseRepository courseRepository,
            ScheduleRepository scheduleRepository,
            MessageRepository messageRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository,
            PointsLeaderboardClientService pointsLeaderboardClientService,
            EnrollmentRepository enrollmentRepository,
            AssignmentRepository assignmentRepository) {

        this.courseRepository = courseRepository;
        this.scheduleRepository = scheduleRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.pointsLeaderboardClientService = pointsLeaderboardClientService;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentRepository = assignmentRepository;
    }

    // ---------------- DASHBOARD ----------------


    @GetMapping("/")
    public String home(Model model, Authentication authentication) {

        // Send visitors who are not logged in to the login page.
        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Course> dashboardCourses;
        List<Assignment> upcomingAssignments = new ArrayList<>();

        if (user.getRole() == Role.STUDENT) {

            // Get only the courses this student is enrolled in.
            List<Enrollment> enrollments =
                    enrollmentRepository.findByStudent(user);

            dashboardCourses = enrollments.stream()
                    .map(Enrollment::getCourse)
                    .toList();

            // Get upcoming assignments from enrolled courses only.
            if (!dashboardCourses.isEmpty()) {
                upcomingAssignments =
                        assignmentRepository
                                .findByCourseInAndDueDateGreaterThanEqualOrderByDueDateAsc(
                                        dashboardCourses,
                                        LocalDate.now()
                                );
            }

        } else {

            // Admins and instructors can see all courses.
            dashboardCourses = courseRepository.findAll();
        }

        model.addAttribute("courses", dashboardCourses);
        model.addAttribute("assignments", upcomingAssignments);
        model.addAttribute("isAdmin", user.getRole() == Role.ADMIN);
        model.addAttribute("activePage", "dashboard");

        return "dashboard";
    }

    // ---------------- COURSES ----------------

    @GetMapping("/courses")
    public String courses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String search,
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

        Pageable pageable = PageRequest.of(
                Math.max(page, 0), 5, sort);

        Specification<Course> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (category != null && !category.isBlank()) {
                predicates.add(
                        cb.equal(root.get("category"), category));
            }

            if (difficulty != null && !difficulty.isBlank()) {
                predicates.add(
                        cb.equal(root.get("difficulty"), difficulty));
            }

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

    @GetMapping("/courses/new")
    public String showCourseForm(Model model) {

        model.addAttribute("course", new Course());
        model.addAttribute("activePage", "courses");

        return "create-course";
    }

    @PostMapping("/courses/new")
    public String saveCourse(
            @Valid @ModelAttribute("course") Course course,
            BindingResult result,
            Model model) {

        if (course.getCategory() == null ||
                !Set.of("Programming", "Design", "Business", "Technology")
                        .contains(course.getCategory())) {

            result.rejectValue(
                    "category",
                    "invalid.category",
                    "Please select a valid category.");
        }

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

    @GetMapping("/courses/{id}")
    public String courseDetails(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean pointsAwarded,
            @RequestParam(defaultValue = "false") boolean pointsError,
            @RequestParam(defaultValue = "false") boolean enrolled,
            Model model,
            Authentication authentication) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        boolean isStudent = user.getRole() == Role.STUDENT;

        boolean alreadyEnrolled = isStudent &&
                enrollmentRepository.existsByStudentAndCourse(user, course);

        model.addAttribute("course", course);
        model.addAttribute("activePage", "courses");
        model.addAttribute("pointsAwarded", pointsAwarded);
        model.addAttribute("pointsError", pointsError);
        model.addAttribute("isStudent", isStudent);
        model.addAttribute("alreadyEnrolled", alreadyEnrolled);
        model.addAttribute("enrolled", enrolled);

        return "course-details";
    }

    // ---------------- COURSE ENROLLMENT ----------------

    @PostMapping("/enroll/{id}")
    public String enrollInCourse(
            @PathVariable Long id,
            Authentication authentication) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            return "redirect:/courses/" + id;
        }

        if (!enrollmentRepository.existsByStudentAndCourse(student, course)) {

            Enrollment enrollment = new Enrollment(student, course);
            enrollmentRepository.save(enrollment);
        }

        return "redirect:/courses/" + id + "?enrolled=true";
    }

    // ---------------- COURSE COMPLETION AND POINTS ----------------

    @PostMapping("/complete-course/{id}")
    public String completeCourse(
            @PathVariable Long id,
            Authentication authentication) {

        Course course = courseRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Course not found"));

        User student = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("Student not found"));

        PointsAwardRequest request = new PointsAwardRequest(
                student.getFullName(),
                course.getTitle(),
                50,
                LocalDate.now()
        );

        boolean success = pointsLeaderboardClientService.awardPoints(request);

        if (success) {
            return "redirect:/courses/" + id + "?pointsAwarded=true";
        }

        return "redirect:/courses/" + id + "?pointsError=true";
    }

    // ---------------- SCHEDULE ----------------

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

    @PostMapping("/schedule")
    public String saveSchedule(
            @Valid @ModelAttribute("schedule") Schedule schedule,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {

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

    @PostMapping("/schedule/{id}/delete")
    public String deleteSchedule(@PathVariable Long id) {

        scheduleRepository.deleteById(id);

        return "redirect:/schedule";
    }

    // ---------------- MESSAGES ----------------

    @GetMapping("/messages")
    public String messages(
            Model model,
            Authentication authentication) {

        String email = authentication.getName();

        model.addAttribute("message", new Message());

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

    // Send a message and automatically notify the recipient.
    @PostMapping("/messages")
    public String sendMessage(
            @Valid @ModelAttribute("message") Message message,
            BindingResult result,
            Model model,
            Authentication authentication) {

        String email = authentication.getName();

        message.setSenderEmail(email);

        if (result.hasErrors()) {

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

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Sender not found"));

        Notification notification = new Notification(
                message.getRecipientEmail(),
                "New message from " + sender.getFullName(),
                "Subject: " + message.getSubject()
        );

        notificationRepository.save(notification);

        return "redirect:/messages";
    }

    // ---------------- NOTIFICATIONS ----------------

    @GetMapping("/notifications")
    public String notifications(
            Model model,
            Authentication authentication) {

        String email = authentication.getName();

        model.addAttribute(
                "notifications",
                notificationRepository
                        .findByRecipientEmailOrderByCreatedAtDesc(email)
        );

        model.addAttribute("activePage", "notifications");

        return "notifications";
    }
}
