
package com.onlinelearning.online_learning_platform.controller;

import com.onlinelearning.online_learning_platform.service.PointsLeaderboardClientService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LeaderboardController {

    private final PointsLeaderboardClientService leaderboardService;

    public LeaderboardController(
            PointsLeaderboardClientService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    // Display the student leaderboard
    @GetMapping("/leaderboard")
    public String showLeaderboard(Model model) {

        model.addAttribute(
                "leaderboard",
                leaderboardService.getLeaderboard()
        );

        model.addAttribute(
                "serviceAvailable",
                leaderboardService.isServiceAvailable()
        );

        return "leaderboard";
    }
}
