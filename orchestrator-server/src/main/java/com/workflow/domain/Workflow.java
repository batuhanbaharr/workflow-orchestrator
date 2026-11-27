package com.workflow.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Workflow {

    private final String id;
    private final String name;
    private final List<Task> tasks = new ArrayList<>();
    private WorkflowStatus status;

    public Workflow(String id, String name) {
        this.id = Objects.requireNonNull(id, "Workflow id must not be null");
        this.name = Objects.requireNonNull(name, "Workflow name must not be null");
        this.status = WorkflowStatus.CREATED;
    }

    public void addTask(Task task) {
        Objects.requireNonNull(task, "Task must not be null");
        if (status != WorkflowStatus.CREATED) {
            throw new IllegalStateException("Cannot add tasks when workflow status is: " + status);
        }
        this.tasks.add(task);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public WorkflowStatus getStatus() {
        return status;
    }
    public List<Task> getTasks() {
        return List.copyOf(tasks);
    }
    public void start() {
        if (status != WorkflowStatus.CREATED) {
            throw new IllegalStateException("Workflow cannot start from status: " + status
            );
        }

        if (tasks.isEmpty()) {
            throw new IllegalStateException("Workflow cannot start without tasks"
            );
        }

        this.status = WorkflowStatus.RUNNING;
    }

    public void complete() {
        if (status != WorkflowStatus.RUNNING) {
            throw new IllegalStateException("Workflow cannot complete from status: " + status);
        }

        boolean allTasksCompleted = tasks.stream()
                .allMatch(task -> task.getStatus() == TaskStatus.COMPLETED);

        if (!allTasksCompleted) {
            throw new IllegalStateException("Workflow cannot complete while tasks are unfinished");
        }

        this.status = WorkflowStatus.COMPLETED;
    }

    public void fail() {
        if (status != WorkflowStatus.RUNNING) {
            throw new IllegalStateException("Workflow cannot fail from status: " + status);
        }

        this.status = WorkflowStatus.FAILED;
    }

    public void cancel() {
        if (status != WorkflowStatus.CREATED &&
                status != WorkflowStatus.RUNNING) {
            throw new IllegalStateException("Workflow cannot be cancelled from status: " + status);
        }

        this.status = WorkflowStatus.CANCELLED;
    }

}
