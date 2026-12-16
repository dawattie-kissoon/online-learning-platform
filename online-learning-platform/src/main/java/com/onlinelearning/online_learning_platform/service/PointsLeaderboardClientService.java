
package com.onlinelearning.online_learning_platform.service;

import com.onlinelearning.online_learning_platform.dto.LeaderboardEntry;
import com.onlinelearning.online_learning_platform.dto.PointsAwardRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class PointsLeaderboardClientService {

    private final RestTemplate restTemplate;

    @Value("${points.service.url:http://localhost:8080}")
    private String pointsServiceUrl;

    private boolean serviceAvailable = true;

    public PointsLeaderboardClientService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Retrieve leaderboard from the microservice.
    public List<LeaderboardEntry> getLeaderboard() {
        try {
            LeaderboardEntry[] entries = restTemplate.getForObject(
                    pointsServiceUrl + "/api/points/leaderboard",
                    LeaderboardEntry[].class
            );

            serviceAvailable = true;

            if (entries == null) {
                return List.of();
            }

            return Arrays.asList(entries);

        } catch (RestClientException exception) {
            serviceAvailable = false;
            return List.of();
        }
    }

    // Send a student's points to the microservice.
    public boolean awardPoints(PointsAwardRequest request) {
        try {
            restTemplate.postForEntity(
                    pointsServiceUrl + "/api/points",
                    request,
                    String.class
            );

            serviceAvailable = true;
            return true;

        } catch (RestClientException exception) {
            serviceAvailable = false;
            return false;
        }
    }

    public boolean isServiceAvailable() {
        return serviceAvailable;
    }
}
