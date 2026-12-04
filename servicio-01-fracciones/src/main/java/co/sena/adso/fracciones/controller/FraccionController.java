package co.sena.adso.fracciones.controller;
import co.sena.adso.fracciones.dto.FraccionRequest;
import co.sena.adso.fracciones.dto.FraccionResponse;
import co.sena.adso.fracciones.dto.MultiplicarRequest;
import co.sena.adso.fracciones.service.FraccionService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping(path = "/api/fracciones", produces = MediaType.APPLICATION_JSON_VALUE)
public class FraccionController {
    private final FraccionService service;
    public FraccionController(FraccionService service) { this.service = service; }
    @PostMapping(path = "/multiplicar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public FraccionResponse multiplicar(@RequestBody MultiplicarRequest request) { return service.multiplicar(request); }
    @PostMapping(path = "/simplificar", consumes = MediaType.APPLICATION_JSON_VALUE)
    public FraccionResponse simplificar(@RequestBody FraccionRequest request) { return service.simplificar(request); }
}
