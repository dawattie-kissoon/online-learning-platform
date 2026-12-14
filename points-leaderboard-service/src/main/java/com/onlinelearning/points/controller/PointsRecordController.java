
package com.onlinelearning.points.controller;

import com.onlinelearning.points.dto.LeaderboardEntry;
import com.onlinelearning.points.model.PointsRecord;
import com.onlinelearning.points.service.PointsRecordService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/points")
public class PointsRecordController {

    private final PointsRecordService pointsRecordService;

    // Connect the controller to the service
    public PointsRecordController(PointsRecordService pointsRecordService) {
        this.pointsRecordService = pointsRecordService;
    }

    // GET: Retrieve all points records
    @GetMapping
    public List<PointsRecord> getAllPointsRecords() {
        return pointsRecordService.getAllPointsRecords();
    }

    // GET: Retrieve one points record by ID
    @GetMapping("/{id}")
    public PointsRecord getPointsRecordById(@PathVariable Long id) {
        return pointsRecordService.getPointsRecordById(id);
    }

    // POST: Award points to a student
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PointsRecord awardPoints(@Valid @RequestBody PointsRecord pointsRecord) {
        return pointsRecordService.awardPoints(pointsRecord);
    }

    // PUT: Update an existing points record
    @PutMapping("/{id}")
    public PointsRecord updatePointsRecord(
            @PathVariable Long id,
            @Valid @RequestBody PointsRecord updatedRecord) {

        return pointsRecordService.updatePointsRecord(id, updatedRecord);
    }

    // DELETE: Delete a points record
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePointsRecord(@PathVariable Long id) {
        pointsRecordService.deletePointsRecord(id);
    }

    // GET: Retrieve the calculated student leaderboard
    @GetMapping("/leaderboard")
    public List<LeaderboardEntry> getLeaderboard() {
        return pointsRecordService.getLeaderboard();
    }
}
