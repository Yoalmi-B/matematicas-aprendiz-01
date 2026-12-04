package co.sena.adso.simulador.client;
import co.sena.adso.simulador.dto.EstadisticaRequest;
import co.sena.adso.simulador.dto.EstadisticaResponse;
import co.sena.adso.simulador.exception.SimuladorException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
@Component
public class EstadisticaClient {
    private final RestClient restClient; private final ObjectMapper objectMapper;
    public EstadisticaClient(RestClient estadisticaRestClient, ObjectMapper objectMapper) { this.restClient=estadisticaRestClient; this.objectMapper=objectMapper; }
    public EstadisticaResponse resumen(EstadisticaRequest request) {
        try {
            return restClient.post().uri("/api/estadistica/resumen").body(request).retrieve().body(EstadisticaResponse.class);
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new SimuladorException(422, "DATOS_RECHAZADOS", mensajeProveedor(ex.getResponseBodyAsString()));
        } catch (HttpServerErrorException | ResourceAccessException ex) {
            throw noDisponible();
        } catch (HttpClientErrorException ex) {
            // El contrato solo define el tratamiento especial del 400; otros estados inesperados no son una respuesta válida.
            throw noDisponible();
        }
    }
    private String mensajeProveedor(String body) {
        try { JsonNode json=objectMapper.readTree(body); if (json.hasNonNull("mensaje")) return json.get("mensaje").asText(); }
        catch (Exception ignored) { }
        return body == null || body.isBlank() ? "El proveedor rechazó los datos." : body;
    }
    private SimuladorException noDisponible() { return new SimuladorException(503, "PROVEEDOR_NO_DISPONIBLE", "El servicio de matemáticas no respondió."); }
}
