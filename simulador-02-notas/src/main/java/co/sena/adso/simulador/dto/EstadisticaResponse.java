package co.sena.adso.simulador.dto;
import java.math.BigDecimal;
public record EstadisticaResponse(Long cantidad, BigDecimal media, BigDecimal mediana, BigDecimal minimo, BigDecimal maximo) {}
