package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanDao;
import com.cts.pwms_Backend.dao.WellnessPlanTaskDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.exception.AssignPlanNotFoundException;
import com.cts.pwms_Backend.model.Patient;
import com.cts.pwms_Backend.model.WellnessPlan;
import com.cts.pwms_Backend.model.WellnessPlanAssign;
import com.cts.pwms_Backend.model.WellnessPlanTask;
import com.cts.pwms_Backend.service.TrackerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class WellnessPlanServiceImpl implements TrackerService {

    @Autowired
    private WellnessPlanTaskDao wellnessPlanTaskDao;

    @Autowired
    private WellnessPlanDao wellnessPlanDao;
    @Autowired
    private PatientDao patientDao;

    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    public WellnessPlan createWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto){
        String planName = createAndAssignWellnessPlanRequestDto.planName();
        int days = createAndAssignWellnessPlanRequestDto.days();
        WellnessPlan newPlan = new WellnessPlan();
        newPlan.setPlanName(planName);
        newPlan.setDays(days);
        WellnessPlan createdNewPlan = wellnessPlanDao.save(newPlan);
        String[][] tasks = createAndAssignWellnessPlanRequestDto.tasks();
        for (int day = 0; day< tasks.length; day++){
            int dayNumber = day+1;
            for (int task = 1; task < tasks[day].length; task++){
                WellnessPlanTask newTask = new WellnessPlanTask();
                newTask.setWellnessPlan(createdNewPlan);
                newTask.setTaskName(tasks[day][task]);
                newTask.setTaskNumber(task);
                newTask.setDayNumber(dayNumber);
                wellnessPlanTaskDao.save(newTask);
            }
        }
        return createdNewPlan;
    }

    public WellnessPlanAssign assignWellnessPlan(WellnessPlan wellnessPlanToAssign, Patient patient){
        WellnessPlanAssign wellnessPlanAssignRecord = new WellnessPlanAssign();
        wellnessPlanAssignRecord.setAssignedDate(LocalDate.now());
        wellnessPlanAssignRecord.setWellnessPlan(wellnessPlanToAssign);
        wellnessPlanAssignRecord.setPatient(patient);
        return wellnessPlanAssignDao.save(wellnessPlanAssignRecord);


//       try{
//           WellnessPlanAssign wellnessPlanAssignRecord = new WellnessPlanAssign();
//           wellnessPlanAssignRecord.setAssignedDate(LocalDate.now());
//           wellnessPlanAssignRecord.setWellnessPlan(wellnessPlanToAssign);
//           wellnessPlanAssignRecord.setPatient(patient);
//           return wellnessPlanAssignDao.save(wellnessPlanAssignRecord);
//       } catch (Exception e) {
//           throw new AssignPlanNotFoundException("Error occured while assigning a plan");
//       }



    };

    public WellnessPlanAssign assignWellnessPlan(AssignPlanRequestDto assignPlanRequestDto) {
        return null;
    }


}
