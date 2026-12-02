package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TaskStateMachine {
    private static final Map<TaskStatus, TaskState> STATES = Map.of(
            TaskStatus.TODO, new TodoState(),
            TaskStatus.IN_PROGRESS, new InProgressState(),
            TaskStatus.BLOCKED, new BlockedState(),
            TaskStatus.IN_REVIEW, new InReviewState(),
            TaskStatus.DONE, new DoneState());

    public void transition(Task task, TaskStatus target) {
        TaskState currentState = STATES.get(task.getStatus());
        currentState.validateTransition(task, target);
        task.setStatus(target);
    }

    /** Undo reverses a recorded transition only while its resulting state is still current. */
    public void undoTransition(Task task, TaskStatus expected, TaskStatus previous) {
        if (task.getStatus() != expected) {
            throw new IllegalStateException("Task status changed since this action");
        }
        if (previous == TaskStatus.IN_PROGRESS && TaskStateChecks.hasUnfinishedDependencies(task)) {
            throw new IllegalStateException("Cannot restore task: unfinished dependencies exist");
        }
        task.setStatus(previous);
    }
}
