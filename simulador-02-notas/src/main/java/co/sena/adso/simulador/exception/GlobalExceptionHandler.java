package co.sena.adso.simulador.exception;
import co.sena.adso.simulador.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(SimuladorException.class)
    public ResponseEntity<ErrorResponse> handleSimulador(SimuladorException ex) {
        return ResponseEntity.status(ex.getStatus()).body(new ErrorResponse(ex.getCodigo(), ex.getMessage()));
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJson(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse("SOLICITUD_INVALIDA", "El cuerpo JSON falta o contiene campos con tipos incorrectos."));
    }
}
