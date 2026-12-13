package personal.todolist.web;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import personal.todolist.models.Task;
import personal.todolist.services.TaskService;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void shouldReturnTasksViewWithTasksInModel() throws Exception {
        List<Task> tasks = List.of(new Task(1L, "Test", false));
        when(taskService.getAllTasks()).thenReturn(tasks);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks"))
                .andExpect(model().attributeExists("tasks"))
                .andExpect(model().attribute("tasks", hasSize(1)))
                .andExpect(model().attribute("tasks", contains(
                        allOf(
                                hasProperty("id", is(1L)),
                                hasProperty("name", is("Test")),
                                hasProperty("completed", is(false))
                        )
                )));
    }

    @Test
    void shouldRenderEmptyTaskListOnHomePage() throws Exception {
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("tasks"))
                .andExpect(model().attribute("tasks", empty()))
                .andExpect(content().string(containsString("Todo List")))
                .andExpect(content().string(not(containsString("class=\"card"))));
    }

    @Test
    void shouldRenderCompletedAndIncompleteTasksWithCorrectStylingAndLinks() throws Exception {
        List<Task> tasks = List.of(
                new Task(1L, "Incomplete task", false),
                new Task(2L, "Completed task", true)
        );
        when(taskService.getAllTasks()).thenReturn(tasks);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<span>Incomplete task</span>")))
                .andExpect(content().string(containsString(
                        "<span class=\"text-decoration-line-through text-dark-emphasis fst-italic\">Completed task</span>")))
                .andExpect(content().string(containsString("href=\"/1/toggle\"")))
                .andExpect(content().string(containsString("href=\"/1/delete\"")))
                .andExpect(content().string(containsString("href=\"/2/toggle\"")))
                .andExpect(content().string(containsString("href=\"/2/delete\"")));
    }

    @Test
    void shouldEscapeHtmlInTaskNameToPreventXss() throws Exception {
        List<Task> tasks = List.of(new Task(1L, "<script>alert('xss')</script>", false));
        when(taskService.getAllTasks()).thenReturn(tasks);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;")))
                .andExpect(content().string(not(containsString("<script>alert('xss')</script>"))));
    }

    @Test
    void shouldCreateTaskAndRedirect() throws Exception {
        mockMvc.perform(post("/")
                .param("title", "New Task"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(taskService, times(1)).createTask("New Task");
    }

    @Test
    void shouldReturnBadRequestWhenCreatingTaskWithoutTitle() throws Exception {
        mockMvc.perform(post("/"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldDeleteTaskAndRedirect() throws Exception {
        mockMvc.perform(get("/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(taskService, times(1)).deleteTask(1L);
    }

    @Test
    void shouldReturnBadRequestWhenDeletingWithInvalidId() throws Exception {
        mockMvc.perform(get("/abc/delete"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldToggleTaskAndRedirect() throws Exception {
        mockMvc.perform(get("/1/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(taskService, times(1)).toggleTask(1L);
    }

    @Test
    void shouldReturnBadRequestWhenTogglingWithInvalidId() throws Exception {
        mockMvc.perform(get("/abc/toggle"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(taskService);
    }

    @Test
    void shouldPropagateExceptionWhenTogglingNonExistentTask() {
        doThrow(new IllegalArgumentException()).when(taskService).toggleTask(999L);

        assertThatThrownBy(() -> mockMvc.perform(get("/999/toggle")))
                .isInstanceOf(ServletException.class)
                .hasCauseInstanceOf(IllegalArgumentException.class);

        verify(taskService, times(1)).toggleTask(999L);
    }

    @Test
    void shouldReturnMethodNotAllowedForUnsupportedHttpMethods() throws Exception {
        mockMvc.perform(delete("/"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(put("/"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(post("/1/delete"))
                .andExpect(status().isMethodNotAllowed());

        mockMvc.perform(post("/1/toggle"))
                .andExpect(status().isMethodNotAllowed());

        verifyNoInteractions(taskService);
    }
}