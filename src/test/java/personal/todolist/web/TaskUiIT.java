package personal.todolist.web;

import org.htmlunit.WebClient;
import org.htmlunit.html.HtmlAnchor;
import org.htmlunit.html.HtmlButton;
import org.htmlunit.html.HtmlForm;
import org.htmlunit.html.HtmlInput;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSpan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import personal.todolist.models.Task;
import personal.todolist.repositories.TaskRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class TaskUiIT {

    @Autowired
    private WebClient webClient;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        webClient.getOptions().setCssEnabled(false);
        webClient.getOptions().setJavaScriptEnabled(false);
    }

    @Test
    void shouldRenderFormWithRequiredTitleInput() throws Exception {
        HtmlPage page = webClient.getPage("http://localhost/");

        assertThat(page.getTitleText()).isEqualTo("ToDo Application");
        HtmlForm form = page.getForms().getFirst();
        assertThat(form.getActionAttribute()).isEqualTo("/");
        assertThat(form.getMethodAttribute()).isEqualToIgnoringCase("POST");

        HtmlInput titleInput = form.getInputByName("title");
        assertThat(titleInput.isRequired()).isTrue();
        assertThat(titleInput.getPlaceholder()).isEqualTo("Add new task...");

        HtmlButton submitButton = form.getOneHtmlElementByAttribute("button", "type", "submit");
        assertThat(submitButton.asNormalizedText()).isEqualTo("Add");
    }

    @Test
    void shouldAddTaskThroughFormSubmission() throws Exception {
        HtmlPage page = webClient.getPage("http://localhost/");

        HtmlForm form = page.getForms().getFirst();
        HtmlInput titleInput = form.getInputByName("title");
        titleInput.type("Buy groceries");

        HtmlButton submitButton = form.getOneHtmlElementByAttribute("button", "type", "submit");
        HtmlPage afterSubmit = submitButton.click();

        List<HtmlSpan> taskSpans = afterSubmit.getByXPath("//div[contains(@class, 'card')]//span");
        assertThat(taskSpans)
                .extracting(HtmlSpan::asNormalizedText)
                .containsExactly("Buy groceries");

        assertThat(taskRepository.findAll())
                .extracting(Task::getName, Task::isCompleted)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Buy groceries", false));
    }

    @Test
    void shouldToggleTaskStylingByClickingToggleLink() throws Exception {
        Task saved = taskRepository.save(new Task(null, "Walk the dog", false));

        HtmlPage page = webClient.getPage("http://localhost/");
        HtmlSpan beforeToggle = page.getFirstByXPath("//div[contains(@class, 'card')]//span");
        assertThat(beforeToggle.getAttribute("class")).doesNotContain("text-decoration-line-through");

        HtmlAnchor toggleLink = page.getAnchorByHref("/" + saved.getId() + "/toggle");
        HtmlPage afterFirstToggle = toggleLink.click();

        HtmlSpan completedSpan = afterFirstToggle.getFirstByXPath("//div[contains(@class, 'card')]//span");
        assertThat(completedSpan.getAttribute("class"))
                .contains("text-decoration-line-through")
                .contains("fst-italic");

        HtmlAnchor toggleLinkAgain = afterFirstToggle.getAnchorByHref("/" + saved.getId() + "/toggle");
        HtmlPage afterSecondToggle = toggleLinkAgain.click();

        HtmlSpan uncompletedSpan = afterSecondToggle.getFirstByXPath("//div[contains(@class, 'card')]//span");
        assertThat(uncompletedSpan.getAttribute("class")).doesNotContain("text-decoration-line-through");
    }

    @Test
    void shouldDeleteTaskByClickingDeleteLink() throws Exception {
        Task saved = taskRepository.save(new Task(null, "Temporary task", false));

        HtmlPage page = webClient.getPage("http://localhost/");
        HtmlAnchor deleteLink = page.getAnchorByHref("/" + saved.getId() + "/delete");
        HtmlPage afterDelete = deleteLink.click();

        List<Object> cards = afterDelete.getByXPath("//div[contains(@class, 'card')]");
        assertThat(cards).isEmpty();
        assertThat(taskRepository.findById(saved.getId())).isEmpty();
    }
}
