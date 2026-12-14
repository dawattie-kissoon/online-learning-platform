
package com.onlinelearning.points.service;

import com.onlinelearning.points.model.PointsRecord;
import com.onlinelearning.points.repository.PointsRecordRepository;
import org.springframework.stereotype.Service;
import com.onlinelearning.points.dto.LeaderboardEntry;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Comparator;

import java.util.List;

@Service
public class PointsRecordService {

    private final PointsRecordRepository pointsRecordRepository;

    // Connect the service to the repository
    public PointsRecordService(PointsRecordRepository pointsRecordRepository) {
        this.pointsRecordRepository = pointsRecordRepository;
    }

    // Get all points records
    public List<PointsRecord> getAllPointsRecords() {
        return pointsRecordRepository.findAll();
    }

    // Find one points record by its ID
    public PointsRecord getPointsRecordById(Long id) {
        return pointsRecordRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Points record not found with ID: " + id));
    }

    // Award points to a student
    public PointsRecord awardPoints(PointsRecord pointsRecord) {
        return pointsRecordRepository.save(pointsRecord);
    }

    // Update an existing points record
    public PointsRecord updatePointsRecord(Long id, PointsRecord updatedRecord) {

        PointsRecord existingRecord = getPointsRecordById(id);

        existingRecord.setStudentName(updatedRecord.getStudentName());
        existingRecord.setCourseName(updatedRecord.getCourseName());
        existingRecord.setPoints(updatedRecord.getPoints());
        existingRecord.setDateAwarded(updatedRecord.getDateAwarded());

        return pointsRecordRepository.save(existingRecord);
    }

    // Delete a points record
    public void deletePointsRecord(Long id) {
        PointsRecord existingRecord = getPointsRecordById(id);
        pointsRecordRepository.delete(existingRecord);
    }

    // Calculate the leaderboard using each student's total points
    public List<LeaderboardEntry> getLeaderboard() {

        // Store each student's name and total points
        Map<String, Integer> studentTotals = new HashMap<>();

        // Get all points records from the database
        List<PointsRecord> records = pointsRecordRepository.findAll();

        // Add together the points belonging to each student
        for (PointsRecord record : records) {
            studentTotals.merge(
                    record.getStudentName(),
                    record.getPoints(),
                    Integer::sum
            );
        }

        // Convert the totals into leaderboard entries
        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : studentTotals.entrySet()) {
            leaderboard.add(
                    new LeaderboardEntry(
                            0,
                            entry.getKey(),
                            entry.getValue()
                    )
            );
        }

        // Sort students from highest to lowest points
        leaderboard.sort(
                Comparator.comparingInt(LeaderboardEntry::getTotalPoints)
                        .reversed()
        );

        // Assign leaderboard positions
        for (int i = 0; i < leaderboard.size(); i++) {
            leaderboard.get(i).setRank(i + 1);
        }

        return leaderboard;
    }


}
