package co.sena.adso.proveedor.dto;
import java.math.BigDecimal;
public record ResumenResponse(long cantidad, BigDecimal media, BigDecimal mediana, BigDecimal minimo, BigDecimal maximo) {}
