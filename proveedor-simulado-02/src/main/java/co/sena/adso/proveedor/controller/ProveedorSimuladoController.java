package co.sena.adso.proveedor.controller;
import co.sena.adso.proveedor.dto.ResumenResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
@RestController
public class ProveedorSimuladoController {
    @PostMapping(path="/api/estadistica/resumen",consumes=MediaType.APPLICATION_JSON_VALUE,produces=MediaType.APPLICATION_JSON_VALUE)
    public ResumenResponse resumen(@RequestBody Object solicitud) {
        // Respuesta fija basada en el ejemplo del contrato; este proveedor temporal NO calcula estadísticas.
        return new ResumenResponse(4,new BigDecimal("2.50"),new BigDecimal("2.50"),new BigDecimal("1"),new BigDecimal("4"));
    }
}
