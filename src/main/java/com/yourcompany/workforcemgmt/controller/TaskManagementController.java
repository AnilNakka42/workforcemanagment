package com.yourcompany.workforcemgmt.controller;

import com.yourcompany.workforcemgmt.common.model.response.Response;
import com.yourcompany.workforcemgmt.common.model.response.TaskDetailsResponse;
import com.yourcompany.workforcemgmt.dto.*;
import com.yourcompany.workforcemgmt.model.enums.Priority;
import com.yourcompany.workforcemgmt.service.TaskManagementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task-mgmt")
public class TaskManagementController {

    private final TaskManagementService taskManagementService;

    public TaskManagementController(TaskManagementService taskManagementService) {
        this.taskManagementService = taskManagementService;
    }

    @GetMapping("/{id}")
    public Response<TaskManagementDto> getTaskById(@PathVariable Long id) {
        return new Response<>(taskManagementService.findTaskById(id));
    }

    @PostMapping("/create")
    public Response<List<TaskManagementDto>> createTasks(@RequestBody TaskCreateRequest request) {
        return new Response<>(taskManagementService.createTasks(request));
    }

    @PostMapping("/update")
    public Response<List<TaskManagementDto>> updateTasks(@RequestBody UpdateTaskRequest request) {
        return new Response<>(taskManagementService.updateTasks(request));
    }

    @PostMapping("/assign-by-ref")
    public Response<String> assignByReference(@RequestBody AssignByReferenceRequest request) {
        return new Response<>(taskManagementService.assignByReference(request));
    }

    @PostMapping("/fetch-by-date/v2")
    public Response<List<TaskManagementDto>> fetchByDate(@RequestBody TaskFetchByDateRequest request) {
        return new Response<>(taskManagementService.fetchTasksByDate(request));
    }
    @PostMapping("/update-priority")
    public Response<String> updateTaskPriorities(@RequestBody UpdatePriorityRequest request) {
        taskManagementService.updateTaskPriorities(request);
        return new Response<>("Priorities updated successfully");
    }

    @GetMapping("/priority/{priority}")
    public Response<List<TaskManagementDto>> getByPriority(@PathVariable Priority priority) {
        List<TaskManagementDto> tasks = taskManagementService.findByPriority(priority);
        return new Response<>(tasks);
    }
    @PostMapping("/{id}/comment")
    public Response<String> addComment(@PathVariable Long id, @RequestBody AddCommentRequest request) {
        taskManagementService.addComment(id, request);
        return new Response<>("Comment added successfully");
    }
    @GetMapping("/taskDetails/{id}")
    public Response<TaskDetailsResponse> getTaskDetails(@PathVariable Long id) {
        TaskDetailsResponse details = taskManagementService.getTaskDetails(id);
        return new Response<>(details);
    }

}
