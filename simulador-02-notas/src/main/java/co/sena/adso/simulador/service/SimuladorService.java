package co.sena.adso.simulador.service;
import co.sena.adso.simulador.client.EstadisticaClient;
import co.sena.adso.simulador.dto.*;
import co.sena.adso.simulador.exception.SimuladorException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
@Service
public class SimuladorService {
    private static final BigDecimal CERO=BigDecimal.ZERO;
    private static final BigDecimal CINCO=BigDecimal.valueOf(5);
    private static final BigDecimal NOTA_APROBACION=new BigDecimal("3.00");
    private final EstadisticaClient estadisticaClient;
    public SimuladorService(EstadisticaClient estadisticaClient) { this.estadisticaClient=estadisticaClient; }

    public SimuladorResponse simular(SimuladorRequest request) {
        validar(request);
        List<EstudianteResponse> resultados=new ArrayList<>(); long aprobados=0; long reprobados=0;
        for (EstudianteRequest estudiante: request.estudiantes()) {
            EstadisticaResponse estadistica=estadisticaClient.resumen(new EstadisticaRequest(estudiante.notas()));
            if (estadistica == null || estadistica.media() == null) {
                throw new SimuladorException(503,"PROVEEDOR_NO_DISPONIBLE","El servicio de matemáticas no respondió.");
            }
            boolean aprobado=estadistica.media().compareTo(NOTA_APROBACION)>=0;
            String estado=aprobado ? "APROBADO" : "REPROBADO";
            if (aprobado) aprobados++; else reprobados++;
            resultados.add(new EstudianteResponse(estudiante.nombre(), estadistica.media(), estado));
        }
        return new SimuladorResponse(resultados, aprobados, reprobados);
    }

    private void validar(SimuladorRequest request) {
        if (request==null || request.estudiantes()==null || request.estudiantes().isEmpty() || request.estudiantes().size()>30) {
            throw invalid("Debe enviar entre 1 y 30 estudiantes.");
        }
        for (EstudianteRequest estudiante: request.estudiantes()) {
            if (estudiante==null || estudiante.nombre()==null || estudiante.nombre().isBlank() || estudiante.notas()==null) {
                throw invalid("Cada estudiante debe tener nombre no vacío y una lista de notas.");
            }
            for (BigDecimal nota: estudiante.notas()) {
                if (nota==null || nota.compareTo(CERO)<0 || nota.compareTo(CINCO)>0) {
                    throw invalid("Cada nota debe estar entre 0 y 5.");
                }
            }
        }
    }
    private SimuladorException invalid(String mensaje) { return new SimuladorException(400,"SOLICITUD_INVALIDA",mensaje); }
}
