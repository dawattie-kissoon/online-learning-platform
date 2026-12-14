
package com.onlinelearning.online_learning_platform.dto;

public class LeaderboardEntry {

    private int rank;
    private String studentName;
    private int totalPoints;

    public LeaderboardEntry() {
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }
}
