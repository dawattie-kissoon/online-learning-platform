
package com.onlinelearning.online_learning_platform.repository;

import com.onlinelearning.online_learning_platform.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Provides database operations for Schedule activities.
@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
}
