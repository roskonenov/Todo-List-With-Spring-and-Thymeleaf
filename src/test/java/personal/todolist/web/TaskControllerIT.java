package personal.todolist.web;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import personal.todolist.models.Task;
import personal.todolist.repositories.TaskRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void shouldLoadTasksPage() throws Exception {
        Task saved = taskRepository.save(new Task(null, "Task to show", false));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks"))
                .andExpect(model().attributeExists("tasks"))
                .andExpect(model().attribute("tasks", hasSize(1)))
                .andExpect(model().attribute("tasks", contains(
                        allOf(
                                hasProperty("id", is(saved.getId())),
                                hasProperty("name", is("Task to show")),
                                hasProperty("completed", is(false))
                        )
                )));
    }

    @Test
    void shouldCreateTask() throws Exception {
        mockMvc.perform(post("/")
                .param("title", "Created Task"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        List<Task> tasks = taskRepository.findAll();
        assertThat(tasks).hasSize(1);
        assertThat(tasks.getFirst().getName()).isEqualTo("Created Task");
        assertThat(tasks.getFirst().isCompleted()).isFalse();
    }

    @Test
    void shouldReturnBadRequestWhenCreatingTaskWithoutTitle() throws Exception {
        mockMvc.perform(post("/"))
                .andExpect(status().isBadRequest());

        assertThat(taskRepository.findAll()).isEmpty();
    }

    @Test
    void shouldDeleteTask() throws Exception {
        Task task = taskRepository.save(new Task(null, "Task to Delete", false));

        mockMvc.perform(get("/" + task.getId() + "/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertThat(taskRepository.findById(task.getId())).isEmpty();
    }

    @Test
    void shouldKeepOtherTasksWhenDeletingNonExistentTask() throws Exception {
        Task existing = taskRepository.save(new Task(null, "Existing Task", false));

        mockMvc.perform(get("/999999/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertThat(taskRepository.findAll())
                .extracting(Task::getId)
                .containsExactly(existing.getId());
    }

    @Test
    void shouldToggleTask() throws Exception {
        Task task = taskRepository.save(new Task(null, "Task to Toggle", false));

        mockMvc.perform(get("/" + task.getId() + "/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        Task toggled = taskRepository.findById(task.getId()).orElseThrow();
        assertTrue(toggled.isCompleted());
    }

    @Test
    void shouldThrowWhenTogglingNonExistentTask() {
        assertThatThrownBy(() -> mockMvc.perform(get("/999999/toggle")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldCompleteFullTaskLifecycleAndPreserveOrderAfterToggle() throws Exception {
        mockMvc.perform(post("/").param("title", "First task"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/").param("title", "Second task"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/").param("title", "Third task"))
                .andExpect(status().is3xxRedirection());

        List<Task> created = taskRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        assertThat(created).hasSize(3);
        Long firstId = created.get(0).getId();
        Long secondId = created.get(1).getId();
        Long thirdId = created.get(2).getId();

        // Toggle first task -> completed=true, order must remain [first, second, third]
        mockMvc.perform(get("/" + firstId + "/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tasks", contains(
                        allOf(hasProperty("id", is(firstId)), hasProperty("completed", is(true))),
                        allOf(hasProperty("id", is(secondId)), hasProperty("completed", is(false))),
                        allOf(hasProperty("id", is(thirdId)), hasProperty("completed", is(false)))
                )));

        // Toggle first task back -> completed=false
        mockMvc.perform(get("/" + firstId + "/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        assertFalse(taskRepository.findById(firstId).orElseThrow().isCompleted());

        // Delete second task -> [first, third] remain
        mockMvc.perform(get("/" + secondId + "/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tasks", contains(
                        hasProperty("id", is(firstId)),
                        hasProperty("id", is(thirdId))
                )));
    }

    @Test
    void shouldReturnOkOnHealthCheckPing() throws Exception {
        mockMvc.perform(get("/ping"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }
}