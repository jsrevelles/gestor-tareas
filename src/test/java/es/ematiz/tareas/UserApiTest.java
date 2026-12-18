package es.ematiz.tareas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import es.ematiz.tareas.task.TaskRepository;
import es.ematiz.tareas.user.UserRepository;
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
class UserApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRepository users;

    @Autowired
    TaskRepository tasks;

    @BeforeEach
    void limpiar() {
        tasks.deleteAll();
        users.deleteAll();
    }

    private ResultActions crear(String name, String email) throws Exception {
        String json = "{\"name\":\"" + name + "\",\"email\":\"" + email + "\"}";
        return mvc.perform(
                post("/api/users").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void creaUnUsuarioYNormalizaElEmail() throws Exception {
        crear("Luis", "Luis@Example.com")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Luis"))
                .andExpect(jsonPath("$.email").value("luis@example.com"));
    }

    @Test
    void noPermiteEmailsRepetidos() throws Exception {
        crear("Ana", "ana@example.com");
        crear("Otra Ana", "ana@example.com").andExpect(status().isConflict());
    }

    @Test
    void rechazaUnEmailNoValido() throws Exception {
        crear("Luis", "no-es-un-email").andExpect(status().isBadRequest());
    }

    @Test
    void listaLosUsuariosPorNombre() throws Exception {
        crear("Marta", "marta@example.com");
        crear("Ana", "ana@example.com");
        mvc.perform(get("/api/users"))
                .andExpect(jsonPath("$[0].name").value("Ana"))
                .andExpect(jsonPath("$[1].name").value("Marta"));
    }

    @Test
    void devuelve404SiElUsuarioNoExiste() throws Exception {
        mvc.perform(get("/api/users/999")).andExpect(status().isNotFound());
    }
}
