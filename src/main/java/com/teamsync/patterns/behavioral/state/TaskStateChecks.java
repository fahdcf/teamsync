package com.teamsync.patterns.behavioral.state;

import com.teamsync.entity.Task;
import com.teamsync.enums.TaskStatus;

final class TaskStateChecks {
    private TaskStateChecks() {
    }

    static boolean hasUnfinishedDependencies(Task task) {
        return task.getDependencies().stream()
                .anyMatch(dependency -> dependency.getStatus() != TaskStatus.DONE);
    }

    static void requireCompletedSubtasks(Task task, String action) {
        if (task.getSubtasks().stream().anyMatch(subtask -> !subtask.isCompleted())) {
            throw new IllegalStateException("Cannot " + action + ": complete all subtasks first");
        }
    }

    static IllegalStateException invalidTransition(Task task, TaskStatus target) {
        return new IllegalStateException("Invalid transition: " + task.getStatus() + " → " + target);
    }
}
