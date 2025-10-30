package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.PatientDao;
import com.cts.pwms_Backend.dao.WellnessPlanAssignDao;
import com.cts.pwms_Backend.dao.WellnessPlanDao;
import com.cts.pwms_Backend.dao.WellnessPlanTaskDao;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.WellnessPlanDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.service.WellnessPlanService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class WellnessPlanServiceImpl implements WellnessPlanService {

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









    };

    @Transactional
    @Override
    public WellnessPlanDto get2DArrayWellnessPlanById(int wellnessPlanId) {
        WellnessPlan plan = wellnessPlanDao.findById(wellnessPlanId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Wellness Plan not found with ID: " + wellnessPlanId
                ));

        List<WellnessPlanTask> allTasks = plan.getWellnessPlanTasks();

        Map<Integer, List<WellnessPlanTask>> tasksByDay = allTasks.stream()
                .collect(Collectors.groupingBy(WellnessPlanTask::getDayNumber));

        List<String[]> tasks2DList = tasksByDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Integer dayNumber = entry.getKey();
                    List<WellnessPlanTask> dailyTasks = entry.getValue();

                    dailyTasks.sort(Comparator.comparing(WellnessPlanTask::getTaskNumber));

                    String[] dailyTaskArray = new String[1 + dailyTasks.size()];

                    dailyTaskArray[0] = String.valueOf(dayNumber);

                    for (int i = 0; i < dailyTasks.size(); i++) {
                        dailyTaskArray[i + 1] = dailyTasks.get(i).getTaskName();
                    }

                    return dailyTaskArray;
                })
                .collect(Collectors.toList());

        String[][] tasks2DArray = tasks2DList.toArray(new String[0][]);

        return new WellnessPlanDto(
                plan.getId(),
                plan.getPlanName(),
                plan.getDays(),
                tasks2DArray
        );
    }


    @Transactional
    @Override
    public String[][] get2DArrayTaskStatusById(int assignId) {
        WellnessPlanAssign assignment = wellnessPlanAssignDao.findById(assignId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Wellness Plan Assignment not found with ID: " + assignId
                ));

        WellnessPlan plan = assignment.getWellnessPlan();
        List<Tracker> trackers = assignment.getTrackers();
        List<WellnessPlanTask> allTasks = plan.getWellnessPlanTasks();

        Map<Integer, Tracker> trackerMap = trackers.stream()
                .collect(Collectors.toMap(
                        tracker -> tracker.getWellnessPlanTask().getId(),
                        Function.identity()
                ));

        Map<Integer, List<WellnessPlanTask>> tasksByDay = allTasks.stream()
                .collect(Collectors.groupingBy(WellnessPlanTask::getDayNumber));

        // 3. Convert grouped tasks and statuses into the required 2D array structure
        List<String[]> status2DList = tasksByDay.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    Integer dayNumber = entry.getKey();
                    List<WellnessPlanTask> dailyTasks = entry.getValue();


                    dailyTasks.sort(Comparator.comparing(WellnessPlanTask::getTaskNumber));

                    String[] dailyStatusArray = new String[1 + dailyTasks.size()];
                    dailyStatusArray[0] = String.valueOf(dayNumber);

                    for (int i = 0; i < dailyTasks.size(); i++) {
                        WellnessPlanTask task = dailyTasks.get(i);
                        Tracker tracker = trackerMap.get(task.getId());

                        String statusName = tracker != null ? tracker.getTaskStatus().name() : "Not_Started";

                        dailyStatusArray[i + 1] = statusName;
                    }

                    return dailyStatusArray;
                })
                .collect(Collectors.toList());

        return status2DList.toArray(new String[0][]);
    }
}
