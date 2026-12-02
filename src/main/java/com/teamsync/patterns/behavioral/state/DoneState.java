package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

final class DoneState implements TaskState {
    @Override
    public void validateTransition(Task task, TaskStatus target) {
        throw TaskStateChecks.invalidTransition(task, target);
    }
}
