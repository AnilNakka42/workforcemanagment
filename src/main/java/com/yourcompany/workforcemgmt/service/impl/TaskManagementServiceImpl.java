package com.yourcompany.workforcemgmt.service.impl;

import com.yourcompany.workforcemgmt.common.exception.ResourceNotFoundException;
import com.yourcompany.workforcemgmt.common.model.response.TaskDetailsResponse;
import com.yourcompany.workforcemgmt.dto.*;
import com.yourcompany.workforcemgmt.mapper.ITaskManagementMapper;
import com.yourcompany.workforcemgmt.model.TaskActivity;
import com.yourcompany.workforcemgmt.model.TaskComment;
import com.yourcompany.workforcemgmt.model.TaskManagement;
import com.yourcompany.workforcemgmt.model.enums.Priority;
import com.yourcompany.workforcemgmt.model.enums.Task;
import com.yourcompany.workforcemgmt.model.enums.TaskStatus;
import com.yourcompany.workforcemgmt.repository.TaskRepository;
import com.yourcompany.workforcemgmt.service.TaskManagementService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;
    private final AtomicLong idCounter = new AtomicLong(0);


    public TaskManagementServiceImpl(TaskRepository taskRepository, ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            createdTasks.add(taskRepository.save(newTask));
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));

            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(request.getReferenceId(), request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)
                    .toList();

            if (!tasksOfType.isEmpty()) {
                for (TaskManagement taskToUpdate : tasksOfType) {
                   taskToUpdate.setAssigneeId(request.getAssigneeId());
                   taskToUpdate.setStatus(TaskStatus.CANCELLED);
                    taskRepository.save(taskToUpdate);
                }
            }

            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(request.getReferenceId());
            newTask.setReferenceType(request.getReferenceType());
            newTask.setTask(taskType);
            newTask.setAssigneeId(request.getAssigneeId());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task reassigned.");
            taskRepository.save(newTask);
        }

        return "Tasks assigned successfully for reference " + request.getReferenceId();
    }

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssigneeIds());
        Long start = request.getStartDate();
        Long end = request.getEndDate();
        List<TaskManagement> filteredTasks = tasks.stream()
//                .filter(task -> {
//                    return true;
//                })
                // .filter(task -> task.getStatus() != TaskStatus.CANCELLED)
                .filter(task -> task.getTaskDeadlineTime() != null)
                .filter(task ->
                        (task.getTaskDeadlineTime() >= start && task.getTaskDeadlineTime() <= end && task.getStatus() != TaskStatus.CANCELLED &&
                                task.getStatus() != TaskStatus.COMPLETED)
                                ||
                                (task.getTaskDeadlineTime() < start && task.getStatus() != TaskStatus.COMPLETED && task.getStatus() != TaskStatus.CANCELLED)
                )
                .toList();
        return taskMapper.modelListToDtoList(filteredTasks);
    }

    @Override
    public void updateTaskPriorities(UpdatePriorityRequest request) {
        for (UpdatePriorityRequest.RequestItem item : request.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + item.getTaskId()));

            if (item.getPriority() != null) {
                task.setPriority(item.getPriority());
            }
            long newId = idCounter.incrementAndGet();
            taskRepository.addActivity(new TaskActivity(
                    newId,
                    task.getId(),
                    request.getUpdatedBy() +" changed the priority to  " + item.getPriority(),
                    System.currentTimeMillis()
            ));

            taskRepository.save(task);
        }
    }

    @Override
    public List<TaskManagementDto> findByPriority(Priority priority) {
        List<TaskManagement> tasks = taskRepository.findAll().stream()
                .filter(task -> task.getPriority() == priority)
                .toList();
        return taskMapper.modelListToDtoList(tasks);
    }

    @Override
    public void addComment(Long taskId, AddCommentRequest request) {
       taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        long newId = idCounter.incrementAndGet();
        TaskComment comment = new TaskComment(
                newId,
                taskId,
                request.getCommenter(),
                request.getComment(),
                System.currentTimeMillis()
        );
        taskRepository.addComment(comment);

    }
    @Override
    public TaskDetailsResponse getTaskDetails(Long taskId) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        List<TaskComment> comments = taskRepository.getCommentsByTaskId(taskId);
        List<TaskActivity> activities = taskRepository.getActivitiesByTaskId(taskId);
        return new TaskDetailsResponse(taskMapper.modelToDto(task), comments, activities);
    }

}
