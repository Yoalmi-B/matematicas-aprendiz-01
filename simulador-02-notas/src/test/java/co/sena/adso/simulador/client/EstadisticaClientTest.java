package co.sena.adso.simulador.client;

import co.sena.adso.simulador.dto.EstadisticaRequest;
import co.sena.adso.simulador.exception.SimuladorException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class EstadisticaClientTest {
    RestClient.Builder builder;
    MockRestServiceServer server;
    EstadisticaClient client;

    @BeforeEach void setUp() {
        builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new EstadisticaClient(builder.baseUrl("http://proveedor-prueba").build(), new ObjectMapper());
    }

    @Test void resumen_enviaValoresYLeeRespuesta() {
        server.expect(requestTo("http://proveedor-prueba/api/estadistica/resumen"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().json("{\"valores\":[3.0,4.0]}"))
            .andRespond(withSuccess("{\"cantidad\":2,\"media\":3.50,\"mediana\":3.50,\"minimo\":3,\"maximo\":4}", MediaType.APPLICATION_JSON));
        var response = client.resumen(new EstadisticaRequest(List.of(new BigDecimal("3.0"), new BigDecimal("4.0"))));
        assertEquals(0, new BigDecimal("3.50").compareTo(response.media()));
        server.verify();
    }

    @Test void resumen_proveedor400SeConvierteEn422YCopiaMensaje() {
        server.expect(requestTo("http://proveedor-prueba/api/estadistica/resumen"))
            .andRespond(withBadRequest().contentType(MediaType.APPLICATION_JSON)
                .body("{\"codigo\":\"LISTA_VACIA\",\"mensaje\":\"No hay valores\"}"));
        SimuladorException ex = assertThrows(SimuladorException.class,
            () -> client.resumen(new EstadisticaRequest(List.of())));
        assertEquals(422, ex.getStatus());
        assertEquals("DATOS_RECHAZADOS", ex.getCodigo());
        assertEquals("No hay valores", ex.getMessage());
        server.verify();
    }

    @Test void resumen_proveedor500SeConvierteEn503() {
        server.expect(requestTo("http://proveedor-prueba/api/estadistica/resumen")).andRespond(withServerError());
        SimuladorException ex = assertThrows(SimuladorException.class,
            () -> client.resumen(new EstadisticaRequest(List.of(BigDecimal.ONE))));
        assertEquals(503, ex.getStatus());
        assertEquals("PROVEEDOR_NO_DISPONIBLE", ex.getCodigo());
        server.verify();
    }
}
