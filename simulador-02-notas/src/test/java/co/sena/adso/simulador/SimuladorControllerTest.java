package co.sena.adso.simulador;

import co.sena.adso.simulador.client.EstadisticaClient;
import co.sena.adso.simulador.dto.EstadisticaResponse;
import co.sena.adso.simulador.exception.SimuladorException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SimuladorControllerTest {
    @Autowired MockMvc mvc;
    @MockBean EstadisticaClient estadisticaClient;

    @BeforeEach void resetMock() { reset(estadisticaClient); }

    @Test void simular_usaMediaDelProveedorYConsolidaResultados() throws Exception {
        when(estadisticaClient.resumen(any()))
            .thenReturn(new EstadisticaResponse(3L, new BigDecimal("3.43"), null, null, null))
            .thenReturn(new EstadisticaResponse(2L, new BigDecimal("2.55"), null, null, null));
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON).content("""
            {"estudiantes":[{"nombre":"Ana","notas":[3.5,4.0,2.8]},{"nombre":"Luis","notas":[2.0,3.1]}]}
            """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estudiantes[0].media").value(3.43))
            .andExpect(jsonPath("$.estudiantes[0].estado").value("APROBADO"))
            .andExpect(jsonPath("$.estudiantes[1].media").value(2.55))
            .andExpect(jsonPath("$.estudiantes[1].estado").value("REPROBADO"))
            .andExpect(jsonPath("$.aprobados").value(1))
            .andExpect(jsonPath("$.reprobados").value(1));
        verify(estadisticaClient, times(2)).resumen(any());
    }

    @Test void simular_mediaExactaDeTresApruebaYAceptaNotasEnLosLimites() throws Exception {
        when(estadisticaClient.resumen(any())).thenReturn(new EstadisticaResponse(2L, new BigDecimal("3.00"), null, null, null));
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":[{\"nombre\":\"Ana\",\"notas\":[0,5]}]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estudiantes[0].estado").value("APROBADO"))
            .andExpect(jsonPath("$.aprobados").value(1))
            .andExpect(jsonPath("$.reprobados").value(0));
        verify(estadisticaClient, times(1)).resumen(any());
    }

    @Test void simular_aceptaTreintaEstudiantes() throws Exception {
        when(estadisticaClient.resumen(any())).thenReturn(new EstadisticaResponse(1L, new BigDecimal("3.00"), null, null, null));
        StringBuilder estudiantes = new StringBuilder("[");
        for (int i = 0; i < 30; i++) {
            if (i > 0) estudiantes.append(',');
            estudiantes.append("{\"nombre\":\"Estudiante ").append(i + 1).append("\",\"notas\":[3]}");
        }
        estudiantes.append(']');
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":" + estudiantes + "}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.estudiantes.length()").value(30))
            .andExpect(jsonPath("$.aprobados").value(30));
        verify(estadisticaClient, times(30)).resumen(any());
    }

    @Test void simular_listaDe31EstudiantesDevuelve400SinProveedor() throws Exception {
        StringBuilder estudiantes = new StringBuilder("[");
        for (int i = 0; i < 31; i++) {
            if (i > 0) estudiantes.append(',');
            estudiantes.append("{\"nombre\":\"E\",\"notas\":[3]}");
        }
        estudiantes.append(']');
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":" + estudiantes + "}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
        verifyNoInteractions(estadisticaClient);
    }

    @Test void simular_notaFueraDeRangoDevuelve400SinProveedor() throws Exception {
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":[{\"nombre\":\"Ana\",\"notas\":[5.1]}]}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
        verifyNoInteractions(estadisticaClient);
    }

    @Test void simular_nombreVacioDevuelve400SinProveedor() throws Exception {
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":[{\"nombre\":\" \",\"notas\":[3]}]}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
        verifyNoInteractions(estadisticaClient);
    }

    @Test void simular_proveedorRechazaDevuelve422ConMensaje() throws Exception {
        when(estadisticaClient.resumen(any())).thenThrow(new SimuladorException(422, "DATOS_RECHAZADOS", "Lista vacía"));
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":[{\"nombre\":\"Ana\",\"notas\":[]}]}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.codigo").value("DATOS_RECHAZADOS"))
            .andExpect(jsonPath("$.mensaje").value("Lista vacía"));
    }

    @Test void simular_proveedorCaidoDevuelve503() throws Exception {
        when(estadisticaClient.resumen(any())).thenThrow(new SimuladorException(503, "PROVEEDOR_NO_DISPONIBLE", "El servicio de matemáticas no respondió."));
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":[{\"nombre\":\"Ana\",\"notas\":[3]}]}"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.codigo").value("PROVEEDOR_NO_DISPONIBLE"));
    }

    @Test void simular_solicitudVaciaDevuelve400SinProveedor() throws Exception {
        mvc.perform(post("/api/simulador/notas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"estudiantes\":[]}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
        verifyNoInteractions(estadisticaClient);
    }
}
