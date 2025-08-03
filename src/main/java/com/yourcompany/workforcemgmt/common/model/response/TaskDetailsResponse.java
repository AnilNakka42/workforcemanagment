package com.yourcompany.workforcemgmt.common.model.response;

import com.yourcompany.workforcemgmt.dto.TaskManagementDto;
import com.yourcompany.workforcemgmt.model.TaskActivity;
import com.yourcompany.workforcemgmt.model.TaskComment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskDetailsResponse {
    private TaskManagementDto task;
    private List<TaskComment> comments;
    private List<TaskActivity> activityHistory;
}
