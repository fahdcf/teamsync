# Task State

`TaskStatus` is the enum stored on the task. `TaskState` is an interface with
one method to validate a requested transition. `TodoState`, `InProgressState`,
`BlockedState`, `InReviewState`, and `DoneState` each implement the rules
for their status.

`TaskStateMachine` looks up the class for the task's current status, calls
its validation method, and sets the new status if validation succeeds.
`TodoState` checks dependencies before starting. `InProgressState` checks
subtasks before review, and `InReviewState` checks them again before completion.

Task services and the status command still handle saving. Undo restores the
recorded prior status after checking that the action's resulting status is
still current and that dependencies are complete when restoring IN_PROGRESS.
