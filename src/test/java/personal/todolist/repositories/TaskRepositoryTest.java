package personal.todolist.repositories;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import personal.todolist.models.Task;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndFindTask() {
        Task task = new Task(null, "Test", false);

        Task saved = taskRepository.save(task);
        Optional<Task> found = taskRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isNotNull();
        assertThat(found.get().getName()).isEqualTo("Test");
        assertThat(found.get().isCompleted()).isFalse();
    }

    @Test
    void shouldReturnAllTasks() {
        Task first = taskRepository.save(new Task(null, "Task1", false));
        Task second = taskRepository.save(new Task(null, "Task2", true));

        List<Task> all = taskRepository.findAll();

        assertThat(all).hasSize(2);
        assertThat(all.getFirst().getId()).isEqualTo(first.getId());
        assertThat(all.getLast().getId()).isEqualTo(second.getId());
        assertThat(all.getFirst().getName()).isEqualTo("Task1");
        assertThat(all.getLast().getName()).isEqualTo("Task2");
        assertFalse(all.getFirst().isCompleted());
        assertTrue(all.getLast().isCompleted());
    }

    @Test
    void shouldReturnAllTasksSortedByIdAscending() {
        Task first = taskRepository.save(new Task(null, "First", false));
        Task second = taskRepository.save(new Task(null, "Second", true));
        Task third = taskRepository.save(new Task(null, "Third", false));

        List<Task> sorted = taskRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));

        assertThat(sorted)
                .extracting(Task::getId)
                .containsExactly(first.getId(), second.getId(), third.getId());
    }

    @Test
    void shouldPersistUpdatedTaskFields() {
        Task saved = taskRepository.saveAndFlush(new Task(null, "Original", false));

        saved.setName("Updated").setCompleted(true);
        taskRepository.saveAndFlush(saved);
        entityManager.clear();

        Task reloaded = taskRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Updated");
        assertThat(reloaded.isCompleted()).isTrue();
    }

    @Test
    void shouldDeleteTask() {
        Task saved = taskRepository.save(new Task(null, "Test", false));

        taskRepository.deleteById(saved.getId());
        Optional<Task> found = taskRepository.findById(saved.getId());

        assertThat(found).isEmpty();
    }

    @Test
    void shouldReturnEmptyWhenFindingNonExistentTask() {
        Optional<Task> found = taskRepository.findById(999_999L);

        assertThat(found).isEmpty();
    }

    @Test
    void shouldNotAffectOtherTasksWhenDeletingNonExistentTask() {
        Task existing = taskRepository.saveAndFlush(new Task(null, "Keep me", false));

        taskRepository.deleteById(999_999L);
        taskRepository.flush();

        assertThat(taskRepository.findAll())
                .extracting(Task::getId)
                .containsExactly(existing.getId());
    }

    @Test
    void shouldPersistTaskWithNullAndEmptyName() {
        Task nullName = taskRepository.saveAndFlush(new Task(null, null, false));
        Task emptyName = taskRepository.saveAndFlush(new Task(null, "", true));
        entityManager.clear();

        assertThat(taskRepository.findById(nullName.getId())).get()
                .extracting(Task::getName, Task::isCompleted)
                .containsExactly(null, false);
        assertThat(taskRepository.findById(emptyName.getId())).get()
                .extracting(Task::getName, Task::isCompleted)
                .containsExactly("", true);
    }

    @Test
    void shouldFailWhenTaskNameExceedsDefaultColumnLength() {
        String tooLongName = "a".repeat(256);

        assertThatThrownBy(() -> taskRepository.saveAndFlush(new Task(null, tooLongName, false)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}