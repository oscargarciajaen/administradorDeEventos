package daw2a.gestioneventos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OpenApiContractSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void login_flujoCorrecto_conDatosDePrueba_devuelve200_conAuthResponse() throws Exception {
        // Contrasta POST /auth/login (200) con openapi.yaml (Auth)
        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"testuser","email":"testuser@example.com","password":"password123"}
                                """))
                .andExpect(status().isOk());

        String body = """
                {"username":"testuser","password":"password123"}
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.username").value("testuser"));
    }

    @Test
    void login_errorCredencialesInvalidas_devuelve401_conApiError() throws Exception {
        // Contrasta POST /auth/login error (401) con openapi.yaml: ApiError con status/error/message/path
        String body = """
                {"username":"organizador_test","password":"incorrecta"}
                """;
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.path").value("/auth/login"));
    }

    @Test
    void eventos_sinToken_devuelve401_conApiError_contrasteSliceEventos() throws Exception {
        // Contrasta GET /eventos sin autenticación (401) con openapi.yaml (Eventos)
        mockMvc.perform(get("/eventos"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").isString())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.path").value("/eventos"));
    }
}
