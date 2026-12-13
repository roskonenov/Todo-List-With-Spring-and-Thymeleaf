package personal.todolist;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest
class TodoListApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void mainShouldRunSpringApplication() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            String[] args = {};

            TodoListApplication.main(args);

            springApplication.verify(() -> SpringApplication.run(TodoListApplication.class, args));
        }
    }

}
