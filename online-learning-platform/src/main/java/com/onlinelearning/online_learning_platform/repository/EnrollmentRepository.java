
package com.onlinelearning.online_learning_platform.repository;

import com.onlinelearning.online_learning_platform.model.Enrollment;
import com.onlinelearning.online_learning_platform.model.User;
import com.onlinelearning.online_learning_platform.model.Course;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudent(User student);

    List<Enrollment> findByCourse(Course course);

    Optional<Enrollment> findByStudentAndCourse(
            User student, Course course);

    boolean existsByStudentAndCourse(
            User student, Course course);
}
