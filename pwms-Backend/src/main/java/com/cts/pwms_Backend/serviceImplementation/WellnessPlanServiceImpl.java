package com.cts.pwms_Backend.serviceImplementation;

import com.cts.pwms_Backend.dao.*;
import com.cts.pwms_Backend.dto.AssignPlanRequestDto;
import com.cts.pwms_Backend.dto.CreateAndAssignWellnessPlanRequestDto;
import com.cts.pwms_Backend.dto.WellnessPlanDto;
import com.cts.pwms_Backend.enums.TaskStatus;
import com.cts.pwms_Backend.exception.EntityNotFoundException;
import com.cts.pwms_Backend.exception.PlanNameAlreadyExistException;
import com.cts.pwms_Backend.model.*;
import com.cts.pwms_Backend.service.NotificationService;
import com.cts.pwms_Backend.service.WellnessPlanService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
@Slf4j
public class WellnessPlanServiceImpl implements WellnessPlanService {

    @Autowired
    private WellnessPlanTaskDao wellnessPlanTaskDao;
    @Autowired
    private TrackerDao trackerDao;
    @Autowired
    private WellnessPlanDao wellnessPlanDao;
    @Autowired
    private PatientDao patientDao;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private WellnessPlanAssignDao wellnessPlanAssignDao;

    @Override
    public WellnessPlan createAndAssignWellnessPlan(CreateAndAssignWellnessPlanRequestDto createAndAssignWellnessPlanRequestDto){
        log.debug("createAndAssignWellnessPlan called patientId={} planName={} days={}",
                createAndAssignWellnessPlanRequestDto.patientId(), createAndAssignWellnessPlanRequestDto.planName(), createAndAssignWellnessPlanRequestDto.days());

        Patient patient = patientDao.findById(createAndAssignWellnessPlanRequestDto.patientId()).orElseThrow(() -> {
            log.warn("createAndAssignWellnessPlan patient not found patientId={}", createAndAssignWellnessPlanRequestDto.patientId());
            return new EntityNotFoundException("Patient not found with the given ID");
        });

        Doctor doctor = patient.getDoctor();
        if (doctor == null) {
            log.warn("createAndAssignWellnessPlan doctor null for patientId={}", createAndAssignWellnessPlanRequestDto.patientId());
            throw new EntityNotFoundException("Patient does not have an assigned doctor");
        }

        String planName = createAndAssignWellnessPlanRequestDto.planName();
        if(wellnessPlanDao.existsByPlanNameIgnoringCase(planName)){
            log.warn("createAndAssignWellnessPlan duplicate planName='{}'", planName);
            throw new PlanNameAlreadyExistException("A plan is already exists with name : "+planName);
        }

        int days = createAndAssignWellnessPlanRequestDto.days();
        WellnessPlan newPlan = new WellnessPlan();
        newPlan.setPlanName(planName);
        newPlan.setDays(days);
        WellnessPlan createdNewPlan = wellnessPlanDao.save(newPlan);

        WellnessPlanAssign assign = new WellnessPlanAssign();
        assign.setWellnessPlan(createdNewPlan);
        assign.setAssignedDate(LocalDate.now());
        assign.setPatient(patient);
        assign.setDoctor(doctor);
        WellnessPlanAssign assigned = wellnessPlanAssignDao.save(assign);
        notificationService.createDoctorNotification(doctor.getId(), "You assigned a new plan to Patient : " + patient.getFname());

        String[][] tasks = createAndAssignWellnessPlanRequestDto.tasks();

        for (int day = 0; day < tasks.length; day++) {
            int dayNumber = day + 1;
            for (int task = 0; task < tasks[day].length; task++) {
                int taskNumber = task + 1;

                WellnessPlanTask newTask = new WellnessPlanTask();
                newTask.setWellnessPlan(createdNewPlan);
                newTask.setTaskName(tasks[day][task]);
                newTask.setTaskNumber(taskNumber);
                newTask.setDayNumber(dayNumber);

                WellnessPlanTask saved = wellnessPlanTaskDao.save(newTask);

                Tracker newTracker = new Tracker();
                newTracker.setTaskStatus(TaskStatus.Not_Started);
                newTracker.setWellnessPlanAssign(assigned);
                newTracker.setWellnessPlanTask(saved);
                trackerDao.save(newTracker);

            }
        }

        log.info("createAndAssignWellnessPlan success planId={} patientId={} doctorId={}",
                createdNewPlan.getId(), patient.getId(), doctor.getId());
        return createdNewPlan;
    }


    @Override
    public WellnessPlanAssign assignWellnessPlan(WellnessPlan wellnessPlanToAssign, Patient patient){

        log.debug("assignWellnessPlan called planId={} patientId={}",
                wellnessPlanToAssign != null ? wellnessPlanToAssign.getId() : null,
                patient != null ? patient.getId() : null);

        if (wellnessPlanToAssign == null) {
            log.warn("assignWellnessPlan null wellnessPlan");
            throw new IllegalArgumentException("Wellness plan must not be null");
        }
        if (patient == null) {
            log.warn("assignWellnessPlan null patient");
            throw new IllegalArgumentException("Patient must not be null");
        }

        WellnessPlanAssign wellnessPlanAssignRecord = new WellnessPlanAssign();
        wellnessPlanAssignRecord.setAssignedDate(LocalDate.now());
        wellnessPlanAssignRecord.setWellnessPlan(wellnessPlanToAssign);
        wellnessPlanAssignRecord.setPatient(patient);
        WellnessPlanAssign assign =wellnessPlanAssignDao.save(wellnessPlanAssignRecord);
        List<WellnessPlanTask> tasks = wellnessPlanToAssign.getWellnessPlanTasks();
        for (WellnessPlanTask task:tasks){
            Tracker newTracker = new Tracker();
            newTracker.setTaskStatus(TaskStatus.Not_Started);
            newTracker.setWellnessPlanAssign(assign);
            newTracker.setWellnessPlanTask(task);
            trackerDao.save(newTracker);
        }

        log.info("assignWellnessPlan success assignId={} patientId={} planId={}",
                assign.getId(), patient.getId(), wellnessPlanToAssign.getId());
        return assign;
    };

    @Transactional
    @Override
    public WellnessPlanDto get2DArrayWellnessPlanById(int wellnessPlanId) {
        log.debug("get2DArrayWellnessPlanById called planId={}", wellnessPlanId);
        WellnessPlan plan = wellnessPlanDao.findById(wellnessPlanId).orElseThrow(() -> {
            log.warn("get2DArrayWellnessPlanById plan not found planId={}", wellnessPlanId);
            return new EntityNotFoundException("Wellness plan not found with ID: " + wellnessPlanId);
        });

        List<WellnessPlanTask> allTasks = plan.getWellnessPlanTasks();
        if (allTasks == null || allTasks.isEmpty()) {
            log.warn("get2DArrayWellnessPlanById no tasks planId={}", wellnessPlanId);
        }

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

        log.info("get2DArrayWellnessPlanById success planId={} days={} dayRows={}",
                plan.getId(), plan.getDays(), tasks2DArray.length);

        return new WellnessPlanDto(
                plan.getId(),
                plan.getPlanName(),
                plan.getDays(),
                tasks2DArray
        );
    }

    @Transactional
    public void unassignWellnessPlan(int wellnessPlanAssignId) {
        trackerDao.deleteByWellnessPlanAssignId(wellnessPlanAssignId);
        wellnessPlanAssignDao.deleteById(wellnessPlanAssignId);
    }

    @Transactional
    @Override
    public String[][] get2DArrayTaskStatusById(int assignId) {
        log.debug("get2DArrayTaskStatusById called assignId={}", assignId);
        WellnessPlanAssign assignment = wellnessPlanAssignDao.findById(assignId).orElseThrow(() -> {
            log.warn("get2DArrayTaskStatusById assignment not found assignId={}", assignId);
            return new EntityNotFoundException("Wellness plan assignment not found with ID: " + assignId);
        });

        WellnessPlan plan = assignment.getWellnessPlan();
        if (plan == null) {
            log.warn("get2DArrayTaskStatusById plan null assignId={}", assignId);
            throw new EntityNotFoundException("Assigned wellness plan is missing");
        }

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

        String[][] status2DArray = status2DList.toArray(new String[0][]);

        log.info("get2DArrayTaskStatusById success assignId={} dayRows={} planId={}",
                assignId, status2DArray.length, plan.getId());

        return status2DArray;
    }
}
