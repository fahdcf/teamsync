package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

interface TaskState {
    void validateTransition(Task task, TaskStatus target);
}
