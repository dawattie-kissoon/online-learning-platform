
package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.repository.CourseRepository;
import com.onlinelearning.online_learning_platform.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public AdminController(CourseRepository courseRepository,
                           UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showAdminDashboard(Model model) {

        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("users", userRepository.findAll());

        model.addAttribute("courseCount", courseRepository.count());
        model.addAttribute("userCount", userRepository.count());

        return "admin-dashboard";
    }
}
