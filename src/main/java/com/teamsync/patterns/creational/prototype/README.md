# Project duplication

`Project.copyForDuplication()` creates the new project in the same workspace.
`Task.copyForProject()` creates each new task and a separate checklist whose
entries point to that task. The copies start as new work with reset status,
progress, completion, assignments and deadlines.

`ProjectService.duplicate()` checks access, keeps the board order, selects an
eligible manager and saves the copies in one transaction. Existing JPA cascade
behavior saves each new subtask. Task templates still supply fields to the regular
task creation workflow.
