
package com.onlinelearning.online_learning_platform.repository;

import com.onlinelearning.online_learning_platform.model.Assignment;
import com.onlinelearning.online_learning_platform.model.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AssignmentRepository
        extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseInAndDueDateGreaterThanEqualOrderByDueDateAsc(
            List<Course> courses,
            LocalDate today
    );
}
