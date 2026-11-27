package com.workflow;

import com.workflow.domain.Workflow;
import com.workflow.domain.WorkflowStatus;
import com.workflow.task.HttpTask;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class WorkflowTest {


    @Test
    void workflowShouldStartSuccessfully() {
        Workflow workflow = new Workflow("workflow-001", "User Registration");

        workflow.addTask(new HttpTask("task-001", "Validate User"));

        workflow.start();

        assertEquals(WorkflowStatus.RUNNING, workflow.getStatus());
    }

    @Test
    void workflowShouldNotStartWithoutTasks(){
        Workflow workflow = new Workflow("workflow-001", "User Registration");
        assertThrows(IllegalStateException.class, workflow::start);
    }

    @Test
    void workflowShouldCompleteWhenAllTasksAreCompleted() {
        Workflow workflow = new Workflow("workflow-001", "User Registration");
        HttpTask task = new HttpTask("task-001", "Validate User");

        workflow.addTask(task);

        workflow.start();
        task.start();
        task.complete();

        workflow.complete();

        assertEquals(WorkflowStatus.COMPLETED, workflow.getStatus());
    }

    @Test
    void workflowShouldNotCompleteWhenTasksAreUnfinished() {
        Workflow workflow = new Workflow("workflow-001", "User Registration");

        HttpTask task = new HttpTask("task-001", "Validate User");

        workflow.addTask(task);

        workflow.start();

        assertThrows(IllegalStateException.class, workflow::complete);
    }

    @Test
    void workflowShouldFailSuccessfully() {
        Workflow workflow = new Workflow("workflow-001", "User Registration");

        workflow.addTask(new HttpTask("task-001", "Validate User"));

        workflow.start();
        workflow.fail();

        assertEquals(WorkflowStatus.FAILED, workflow.getStatus());
    }

    @Test
    void workflowShouldCancelSuccessfully() {
        Workflow workflow = new Workflow("workflow-001", "User Registration");

        workflow.cancel();

        assertEquals(WorkflowStatus.CANCELLED, workflow.getStatus());
    }

    @Test
    void completedWorkflowShouldNotBeCancelled() {
        Workflow workflow = new Workflow("workflow-001", "User Registration");

        HttpTask task = new HttpTask("task-001", "Validate User");

        workflow.addTask(task);
        workflow.start();

        task.start();
        task.complete();

        workflow.complete();

        assertThrows(IllegalStateException.class, workflow::cancel);
    }

}
