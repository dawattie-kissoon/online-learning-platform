
package com.onlinelearning.points.repository;

import com.onlinelearning.points.model.PointsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {

}
