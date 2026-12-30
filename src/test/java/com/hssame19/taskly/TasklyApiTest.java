package com.hssame19.taskly;

import com.jayway.jsonpath.JsonPath;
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

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
public class TasklyApiTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired private MockMvcTester mvc;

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
}