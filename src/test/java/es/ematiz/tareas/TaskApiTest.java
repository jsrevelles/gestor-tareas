package es.ematiz.tareas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import es.ematiz.tareas.task.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TaskRepository tasks;

    @BeforeEach
    void limpiar() {
        tasks.deleteAll();
    }

    private ResultActions crear(String json) throws Exception {
        return mvc.perform(
                post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void creaUnaTareaConValoresPorDefecto() throws Exception {
        crear("{\"title\":\"Comprar café\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Comprar café"))
                .andExpect(jsonPath("$.status").value("pendiente"))
                .andExpect(jsonPath("$.priority").value("media"))
                .andExpect(jsonPath("$.completedAt").doesNotExist());
    }

    @Test
    void obtieneUnaTareaPorId() throws Exception {
        String body = crear("{\"title\":\"Revisar correo\"}")
                .andReturn()
                .getResponse()
                .getContentAsString();
        Integer id = JsonPath.read(body, "$.id");
        mvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Revisar correo"));
    }

    @Test
    void listaLasTareas() throws Exception {
        crear("{\"title\":\"Primera\"}");
        crear("{\"title\":\"Segunda\"}");
        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$.total").value(2))
                .andExpect(jsonPath("$.items.length()").value(2));
    }
}
