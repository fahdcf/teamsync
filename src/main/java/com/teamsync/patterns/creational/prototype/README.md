# Task duplication

`Task.copyForDuplication()` uses the current task as the prototype. It returns
the new task that will be saved. The same project, description and priority are
carried over, and the title gets a copy suffix. Each source subtask produces a
new incomplete subtask pointing to the new parent.

`TaskService` authorizes the request and locks the source before copying. The
normal creation path allocates the identifier and Kanban position. JPA saves the
parent and its subtasks in the same transaction with fresh IDs and timestamps.
The copy starts in TODO with no assignments, deadlines, comments, dependencies
or prior activity. The ordinary creation audit identifies the new task.

Task templates continue to supply fields to the regular task creation workflow.
