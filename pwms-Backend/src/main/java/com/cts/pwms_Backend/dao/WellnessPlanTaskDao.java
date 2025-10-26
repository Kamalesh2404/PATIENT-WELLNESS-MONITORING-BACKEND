package com.cts.pwms_Backend.dao;
import com.cts.pwms_Backend.dto.TaskDto;
import com.cts.pwms_Backend.model.WellnessPlanTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WellnessPlanTaskDao extends JpaRepository<WellnessPlanTask, Integer> {
    List<TaskDto> findByWellnessPlanId(int id);
//    List<WellnessPlanTask> findByWellnessPlanDayId(int dayId);
}
