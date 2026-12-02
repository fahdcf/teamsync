package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

final class InProgressState implements TaskState {
    @Override
    public void validateTransition(Task task, TaskStatus target) {
        if (target == TaskStatus.BLOCKED) {
            return;
        }
        if (target != TaskStatus.IN_REVIEW) {
            throw TaskStateChecks.invalidTransition(task, target);
        }
        TaskStateChecks.requireCompletedSubtasks(task, "send task to review");
    }
}
