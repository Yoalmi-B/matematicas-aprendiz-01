package co.sena.adso.simulador.controller;
import co.sena.adso.simulador.dto.SimuladorRequest;
import co.sena.adso.simulador.dto.SimuladorResponse;
import co.sena.adso.simulador.service.SimuladorService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping(path="/api/simulador", produces=MediaType.APPLICATION_JSON_VALUE)
public class SimuladorController {
    private final SimuladorService service;
    public SimuladorController(SimuladorService service) { this.service=service; }
    @PostMapping(path="/notas", consumes=MediaType.APPLICATION_JSON_VALUE)
    public SimuladorResponse simular(@RequestBody SimuladorRequest request) { return service.simular(request); }
}
