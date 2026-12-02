package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

final class TodoState implements TaskState {
    @Override
    public void validateTransition(Task task, TaskStatus target) {
        if (target != TaskStatus.IN_PROGRESS) {
            throw TaskStateChecks.invalidTransition(task, target);
        }
        if (TaskStateChecks.hasUnfinishedDependencies(task)) {
            throw new IllegalStateException("Cannot start task: unfinished dependencies exist");
        }
    }
}
