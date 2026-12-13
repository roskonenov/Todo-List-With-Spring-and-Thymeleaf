package personal.todolist.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import personal.todolist.models.Task;
import personal.todolist.repositories.TaskRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@TestPropertySource(properties = {
        "spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect",
        "spring.jpa.hibernate.ddl-auto=create"
})
class TaskPostgresIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
    }

    @Test
    void shouldPersistAndPreserveIdOrderAfterUpdateInRealPostgres() throws Exception {
        mockMvc.perform(post("/").param("title", "Postgres Task 1"))
                .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/").param("title", "Postgres Task 2"))
                .andExpect(status().is3xxRedirection());

        List<Task> created = taskRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        assertThat(created).hasSize(2);
        Long firstId = created.get(0).getId();
        Long secondId = created.get(1).getId();

        // In PostgreSQL, UPDATE moves the physical tuple; verify explicit ASC ordering keeps first task first
        mockMvc.perform(get("/" + firstId + "/toggle"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("tasks", contains(
                        allOf(
                                hasProperty("id", is(firstId)),
                                hasProperty("name", is("Postgres Task 1")),
                                hasProperty("completed", is(true))
                        ),
                        allOf(
                                hasProperty("id", is(secondId)),
                                hasProperty("name", is("Postgres Task 2")),
                                hasProperty("completed", is(false))
                        )
                )));

        mockMvc.perform(get("/" + firstId + "/delete"))
                .andExpect(status().is3xxRedirection());

        assertThat(taskRepository.findAll())
                .extracting(Task::getId)
                .containsExactly(secondId);
    }
}
