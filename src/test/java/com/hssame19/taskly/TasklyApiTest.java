package com.hssame19.taskly;

import com.hssame19.taskly.persistence.TaskRepository;
import com.jayway.jsonpath.JsonPath;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class TasklyApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired private MockMvcTester mvc;

    @Autowired TaskRepository taskRepository;

    @BeforeEach
    void clean() {
        taskRepository.deleteAll();
    }

    void createTask(String title, String status) {
        mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"" + title + "\", \"description\": \"task description\", \"dueDate\": \"2026-01-15\", \"status\":\"" + status + "\"}")
                .exchange();
    }

    @Test
    void createTask() {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Buy milk at store\",\"description\":\"non dairy\",\"dueDate\":\"2026-01-15\",\"status\":\"DOING\"}");

        assertThat(result)
                .hasStatus(201)
                .bodyJson()
                .hasPathSatisfying("$.title", title -> assertThat(title).isEqualTo("Buy milk at store"))
                .hasPathSatisfying("$.description", desc -> assertThat(desc).isEqualTo("non dairy"))
                .hasPathSatisfying("$.dueDate", dueDate -> assertThat(dueDate).isEqualTo("2026-01-15"))
                .hasPathSatisfying("$.status", status -> assertThat(status).isEqualTo("DOING"));
    }

    @Test
    void createTaskWithoutOptionals() {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Buy milk at store\",\"description\":\"non dairy\"}");

        assertThat(result)
                .hasStatus(201)
                .bodyJson()
                .hasPathSatisfying("$.title", title -> assertThat(title).isEqualTo("Buy milk at store"))
                .hasPathSatisfying("$.description", desc -> assertThat(desc).isEqualTo("non dairy"))
                .hasPathSatisfying("$.dueDate", dueDate -> assertThat(dueDate).isEqualTo(null))
                .hasPathSatisfying("$.status", status -> assertThat(status).isEqualTo("TODO"));
    }

    @Test
    void createTaskWithInvalidStatus() {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Buy milk at store\",\"description\":\"non dairy\",\"status\":\"nonexistent\"}");

        assertThat(result)
                .hasStatus(400);
    }

    @Test
    void createTaskWithBadDate() {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Buy milk at store\",\"description\":\"non dairy\",\"dueDate\":\"01/01/2025\",\"status\":\"DOING\"}");

        assertThat(result)
                .hasStatus(400);
    }

    @Test
    void createdTaskCanBeFetched() throws Exception {
        var created = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Walk the dog\",\"description\":\"\",\"dueDate\":\"2026-01-09\",\"status\":\"TODO\"}")
                .exchange();

        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        assertThat(mvc.get().uri("/tasks/{id}", id))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.title", title -> assertThat(title).isEqualTo("Walk the dog"))
                .hasPathSatisfying("$.description", desc -> assertThat(desc).isEqualTo(""))
                .hasPathSatisfying("$.dueDate", dueDate -> assertThat(dueDate).isEqualTo("2026-01-09"))
                .hasPathSatisfying("$.status", status -> assertThat(status).isEqualTo("TODO"));
    }

    @Test
    void taskDoesntExist() {
        assertThat(mvc.get().uri("/tasks/{id}", "nonexistent"))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\\t", "\\n" })
    void BlankTaskIsRejected(String title) {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":" + "\"" + title + "\"" + "}");

        assertThat(result).hasStatus(400);
    }

    @Test
    void NullTaskIsRejected() {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":null}");

        assertThat(result).hasStatus(400);
    }

    @Test
    void EmptyFieldTaskIsRejected() {
        var result = mvc.post().uri("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}");

        assertThat(result).hasStatus(400);
    }

    @Test
    void createMultipleTasksThenFetchAll() {
        createTask("Buy milk at store", "TODO");
        createTask("Walk the dog", "DOING");
        createTask("Sweep the floor", "DONE");

        var result = mvc.get().uri("/tasks");

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content.length()").isEqualTo(3);

        assertThat(result)
                .bodyJson()
                .extractingPath("$.content[*].title").asList()
                .containsExactly("Sweep the floor", "Walk the dog", "Buy milk at store");
    }

    @Test
    void createMultipleTasksThenFetchWithFilterByStatus() {
        createTask("Buy milk at store", "TODO");
        createTask("Walk the dog", "TODO");
        createTask("Sweep the floor", "DONE");

        var result = mvc.get().uri("/tasks?status=TODO");

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content[*].status").asList()
                .containsExactlyInAnyOrder("TODO", "TODO");
    }

    @Test
    void TryFetchingTaskWithFilterByNonPresentStatus() {
        var result = mvc.get().uri("/tasks?status=DOING");

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$[*].status").asList()
                .isEmpty();
    }

    @Test
    void TryFetchingTaskWithFilterByNonexistingStatus() {
        var result = mvc.get().uri("/tasks?status=nonexisting");

        assertThat(result)
                .hasStatus(400);
    }

    @Test
    void filteredPageShowsOnlyMatchingTasks() {
        createTask("Buy milk at store", "TODO");
        createTask("Walk the dog", "TODO");
        createTask("Sweep the floor", "DONE");

        var result = mvc.get().uri("/tasks?status=DONE&page=0&size=2");

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content.length()").isEqualTo(1);

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.page.totalElements").isEqualTo(1);

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.page.totalPages").isEqualTo(1);
    }

    @Test
    void filteredPagesShowTasksCorrectly() {
        createTask("Walk the dog", "TODO");
        createTask("Buy groceries", "TODO");
        createTask("Mop the floor", "TODO");
        createTask("Replace light bulb", "TODO");
        createTask("Transfer clothes to dryer", "TODO");

        var page1 = mvc.get().uri("/tasks?page=0&size=2");
        var page2 = mvc.get().uri("/tasks?page=1&size=2");
        var page3 = mvc.get().uri("/tasks?page=2&size=2");

        assertThat(page1)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content[*].title").asList()
                .containsExactly("Transfer clothes to dryer", "Replace light bulb");

        assertThat(page2)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content[*].title").asList()
                .containsExactly("Mop the floor", "Buy groceries");

        assertThat(page3)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.content[*].title").asList()
                .containsExactly("Walk the dog");
    }

    @Test
    void getTasksWithNoParameters() {
        var result = mvc.get().uri("/tasks");

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.page.number").isEqualTo(0);

        assertThat(result)
                .bodyJson()
                .extractingPath("$.page.size").isEqualTo(20);
    }

    @Test
    void getTasksWithPageSizeTooBigIsCapped() {
        var result = mvc.get().uri("/tasks?size=10000000");

        assertThat(result)
                .hasStatusOk()
                .bodyJson()
                .extractingPath("$.page.size").isEqualTo(50);
    }

    @Test
    void invalidSizeAndPageNumberThrowsBadRequest() {
        var result = mvc.get().uri("/tasks?page=-1");
        var result2 = mvc.get().uri("/tasks?size=0");
        var result3 = mvc.get().uri("/tasks?page=-1&size=0");

        assertThat(result)
                .hasStatus(HttpStatus.BAD_REQUEST);

        assertThat(result2)
                .hasStatus(HttpStatus.BAD_REQUEST);

        assertThat(result3)
                .hasStatus(HttpStatus.BAD_REQUEST);
    }
}