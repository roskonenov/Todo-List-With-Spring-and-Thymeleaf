package personal.todolist.models;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TaskTest {

    @Test
    void shouldCreateTaskWithNoArgsConstructor() {
        Task task = new Task();

        assertThat(task.getId()).isNull();
        assertThat(task.getName()).isNull();
        assertThat(task.isCompleted()).isFalse();
    }

    @Test
    void shouldCreateTaskWithAllArgsConstructor() {
        Task task = new Task(1L, "Test task", true);

        assertThat(task.getId()).isEqualTo(1L);
        assertThat(task.getName()).isEqualTo("Test task");
        assertThat(task.isCompleted()).isTrue();
    }

    @Test
    void shouldSetIdAndReturnSameTask() {
        Task task = new Task();

        Task result = task.setId(1L);

        assertThat(result).isSameAs(task);
        assertThat(task.getId()).isEqualTo(1L);
    }

    @Test
    void shouldSetNameAndReturnSameTask() {
        Task task = new Task();

        Task result = task.setName("New task");

        assertThat(result).isSameAs(task);
        assertThat(task.getName()).isEqualTo("New task");
    }

    @Test
    void shouldSetCompletedAndReturnSameTask() {
        Task task = new Task();

        Task result = task.setCompleted(true);

        assertThat(result).isSameAs(task);
        assertThat(task.isCompleted()).isTrue();
    }

    @Test
    void shouldSupportChainedSetters() {
        Task task = new Task()
                .setId(1L)
                .setName("Chained task")
                .setCompleted(true);

        assertThat(task.getId()).isEqualTo(1L);
        assertThat(task.getName()).isEqualTo("Chained task");
        assertThat(task.isCompleted()).isTrue();
    }

    @Test
    void shouldCompareTasksByGeneratedLombokEquals() {
        Task first = new Task(1L, "Same task", false);
        Task second = new Task(1L, "Same task", false);

        assertThat(first).isEqualTo(second);
        assertThat(first.hashCode()).isEqualTo(second.hashCode());
    }

    @Test
    void shouldNotBeEqualWhenFieldsOrTypeDiffer() {
        Task base = new Task(1L, "Same task", false);

        assertThat(base).isNotEqualTo(new Task(2L, "Same task", false));
        assertThat(base).isNotEqualTo(new Task(1L, "Different task", false));
        assertThat(base).isNotEqualTo(new Task(1L, "Same task", true));
        assertThat(base).isNotEqualTo(null);
        assertThat(base).isNotEqualTo("Same task");
    }

    @Test
    void shouldGenerateToStringWithTaskFields() {
        Task task = new Task(1L, "Test task", false);

        assertThat(task.toString())
                .contains("id=1")
                .contains("name=Test task")
                .contains("isCompleted=false");
    }
}
