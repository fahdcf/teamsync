package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

final class InReviewState implements TaskState {
    @Override
    public void validateTransition(Task task, TaskStatus target) {
        if (target == TaskStatus.IN_PROGRESS) {
            return;
        }
        if (target != TaskStatus.DONE) {
            throw TaskStateChecks.invalidTransition(task, target);
        }
        TaskStateChecks.requireCompletedSubtasks(task, "complete task");
    }
}
