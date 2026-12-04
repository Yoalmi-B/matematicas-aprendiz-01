package co.sena.adso.simulador.dto;
import java.math.BigDecimal;
import java.util.List;
public record EstadisticaRequest(List<BigDecimal> valores) {}
