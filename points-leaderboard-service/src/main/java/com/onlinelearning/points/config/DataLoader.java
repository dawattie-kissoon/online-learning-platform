
package com.onlinelearning.points.config;

import com.onlinelearning.points.model.PointsRecord;
import com.onlinelearning.points.repository.PointsRecordRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadSampleData(PointsRecordRepository repository) {

        return args -> {

            // Only add sample records if the database is empty
            if (repository.count() == 0) {

                repository.save(new PointsRecord(
                        "Sarah", "Introduction to Java",
                        100, LocalDate.now()
                ));

                repository.save(new PointsRecord(
                        "Sarah", "Web Development Basics",
                        150, LocalDate.now()
                ));

                repository.save(new PointsRecord(
                        "John", "Introduction to Java",
                        120, LocalDate.now()
                ));

                repository.save(new PointsRecord(
                        "Maya", "UI and UX Design",
                        90, LocalDate.now()
                ));

                repository.save(new PointsRecord(
                        "John", "Business Management",
                        60, LocalDate.now()
                ));
            }
        };
    }
}
