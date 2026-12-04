package co.sena.adso.fracciones;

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
class FraccionControllerTest {
    @Autowired MockMvc mvc;

    @Test void multiplicar_simplificaResultado() throws Exception {
        mvc.perform(post("/api/fracciones/multiplicar").contentType(MediaType.APPLICATION_JSON).content("""
            {"a":{"numerador":3,"denominador":4},"b":{"numerador":2,"denominador":9}}
            """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(1))
            .andExpect(jsonPath("$.denominador").value(6)).andExpect(jsonPath("$.compatibilidad").doesNotExist());
    }

    @Test void multiplicar_manejaSignoYDenominadorNegativo() throws Exception {
        mvc.perform(post("/api/fracciones/multiplicar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"a\":{\"numerador\":1,\"denominador\":-2},\"b\":{\"numerador\":3,\"denominador\":4}}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(-3)).andExpect(jsonPath("$.denominador").value(8));
    }

    @Test void multiplicar_ceroDevuelveCeroSobreUno() throws Exception {
        mvc.perform(post("/api/fracciones/multiplicar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"a\":{\"numerador\":0,\"denominador\":5},\"b\":{\"numerador\":8,\"denominador\":9}}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(0)).andExpect(jsonPath("$.denominador").value(1));
    }

    @Test void multiplicar_denominadorCeroDevuelve400() throws Exception {
        mvc.perform(post("/api/fracciones/multiplicar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"a\":{\"numerador\":1,\"denominador\":0},\"b\":{\"numerador\":1,\"denominador\":2}}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("DENOMINADOR_CERO"));
    }

    @Test void multiplicar_fueraDeRangoDevuelve400() throws Exception {
        mvc.perform(post("/api/fracciones/multiplicar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"a\":{\"numerador\":1000001,\"denominador\":2},\"b\":{\"numerador\":1,\"denominador\":2}}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("FUERA_DE_RANGO"));
    }

    @Test void multiplicar_campoFaltanteDevuelve400() throws Exception {
        mvc.perform(post("/api/fracciones/multiplicar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"a\":{\"numerador\":1,\"denominador\":2}}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test void simplificar_reduceFraccion() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":18,\"denominador\":24}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(3)).andExpect(jsonPath("$.denominador").value(4));
    }

    @Test void simplificar_denominadorNegativoDejaSignoEnNumerador() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":6,\"denominador\":-8}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(-3)).andExpect(jsonPath("$.denominador").value(4));
    }

    @Test void simplificar_ceroDevuelveCeroSobreUno() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":0,\"denominador\":-9}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(0)).andExpect(jsonPath("$.denominador").value(1));
    }

    @Test void simplificar_denominadorCeroDevuelve400() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":2,\"denominador\":0}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("DENOMINADOR_CERO"));
    }

    @Test void simplificar_fueraDeRangoDevuelve400() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":2,\"denominador\":1000001}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("FUERA_DE_RANGO"));
    }

    @Test void simplificar_jsonIncorrectoDevuelve400() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":\"dos\",\"denominador\":3}"))
            .andExpect(status().isBadRequest()).andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test void limiteMaximoPermitidoSeAcepta() throws Exception {
        mvc.perform(post("/api/fracciones/simplificar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"numerador\":1000000,\"denominador\":1000000}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.numerador").value(1)).andExpect(jsonPath("$.denominador").value(1));
    }
}
