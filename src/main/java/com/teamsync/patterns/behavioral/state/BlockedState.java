package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

final class BlockedState implements TaskState {
    @Override
    public void validateTransition(Task task, TaskStatus target) {
        if (target != TaskStatus.IN_PROGRESS) {
            throw TaskStateChecks.invalidTransition(task, target);
        }
    }
}
