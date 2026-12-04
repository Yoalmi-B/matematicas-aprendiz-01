package co.sena.adso.simulador.dto;
import java.math.BigDecimal;
import java.util.List;
public record EstudianteRequest(String nombre, List<BigDecimal> notas) {}
