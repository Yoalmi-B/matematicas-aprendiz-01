package co.sena.adso.proveedor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProveedorSimuladoControllerTest {
    @Autowired MockMvc mvc;

    @Test void resumen_devuelveEjemploFijoDelContrato() throws Exception {
        mvc.perform(post("/api/estadistica/resumen").contentType(MediaType.APPLICATION_JSON)
                .content("{\"valores\":[4,1,3,2]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cantidad").value(4))
            .andExpect(jsonPath("$.media").value(2.5))
            .andExpect(jsonPath("$.mediana").value(2.5))
            .andExpect(jsonPath("$.minimo").value(1))
            .andExpect(jsonPath("$.maximo").value(4));
    }
}
