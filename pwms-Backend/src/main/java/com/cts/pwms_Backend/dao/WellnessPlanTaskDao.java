package com.cts.pwms_Backend.dao;
import com.cts.pwms_Backend.dto.TaskDto;
import com.cts.pwms_Backend.model.WellnessPlanTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WellnessPlanTaskDao extends JpaRepository<WellnessPlanTask, Integer> {
    List<TaskDto> findByWellnessPlanId(int id);

    List<WellnessPlanTask> findByWellnessPlanIdAndDayNumber(Integer id, long currentDayNumber);
//    List<WellnessPlanTask> findByWellnessPlanDayId(int dayId);
}
