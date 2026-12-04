package co.sena.adso.fracciones.service;
import co.sena.adso.fracciones.dto.FraccionRequest;
import co.sena.adso.fracciones.dto.FraccionResponse;
import co.sena.adso.fracciones.dto.MultiplicarRequest;
import co.sena.adso.fracciones.exception.ApiException;
import org.springframework.stereotype.Service;
import java.math.BigInteger;
@Service
public class FraccionService {
    private static final long LIMITE = 1_000_000L;

    public FraccionResponse multiplicar(MultiplicarRequest request) {
        if (request == null || request.a() == null || request.b() == null) {
            throw invalid("Se requieren las fracciones a y b con numerador y denominador.");
        }
        validar(request.a());
        validar(request.b());
        BigInteger numerador = BigInteger.valueOf(request.a().numerador()).multiply(BigInteger.valueOf(request.b().numerador()));
        BigInteger denominador = BigInteger.valueOf(request.a().denominador()).multiply(BigInteger.valueOf(request.b().denominador()));
        return normalizar(numerador, denominador);
    }

    public FraccionResponse simplificar(FraccionRequest request) {
        validar(request);
        return normalizar(BigInteger.valueOf(request.numerador()), BigInteger.valueOf(request.denominador()));
    }

    private void validar(FraccionRequest fraccion) {
        if (fraccion == null || fraccion.numerador() == null || fraccion.denominador() == null) {
            throw invalid("La fracción debe incluir numerador y denominador enteros.");
        }
        if (fraccion.denominador() == 0) {
            throw new ApiException("DENOMINADOR_CERO", "El denominador no puede ser cero.");
        }
        if (fueraDeRango(fraccion.numerador()) || fueraDeRango(fraccion.denominador())) {
            throw new ApiException("FUERA_DE_RANGO", "El valor absoluto de cada numerador y denominador debe ser máximo 1 000 000.");
        }
    }

    private boolean fueraDeRango(long valor) { return valor < -LIMITE || valor > LIMITE; }

    private FraccionResponse normalizar(BigInteger numerador, BigInteger denominador) {
        if (numerador.signum() == 0) return new FraccionResponse(0, 1);
        if (denominador.signum() < 0) { numerador = numerador.negate(); denominador = denominador.negate(); }
        BigInteger mcd = numerador.abs().gcd(denominador);
        numerador = numerador.divide(mcd);
        denominador = denominador.divide(mcd);
        return new FraccionResponse(numerador.longValueExact(), denominador.longValueExact());
    }

    private ApiException invalid(String mensaje) { return new ApiException("SOLICITUD_INVALIDA", mensaje); }
}
