package com.yourcompany.workforcemgmt.repository;

import com.yourcompany.workforcemgmt.model.TaskActivity;
import com.yourcompany.workforcemgmt.model.TaskComment;
import com.yourcompany.workforcemgmt.model.TaskManagement;
import com.yourcompany.workforcemgmt.common.model.enums.ReferenceType;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Optional<TaskManagement> findById(Long id);
    TaskManagement save(TaskManagement task);
    List<TaskManagement> findAll();
    List<TaskManagement> findByReferenceIdAndReferenceType(Long referenceId, ReferenceType referenceType);
    List<TaskManagement> findByAssigneeIdIn(List<Long> assigneeIds);
    void addComment(TaskComment comment);
    void addActivity(TaskActivity activity);
    List<TaskComment> getCommentsByTaskId(Long taskId);
    List<TaskActivity> getActivitiesByTaskId(Long taskId);
}
