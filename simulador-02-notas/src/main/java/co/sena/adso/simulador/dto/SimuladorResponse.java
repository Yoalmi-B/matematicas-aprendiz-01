package co.sena.adso.simulador.dto;
import java.util.List;
public record SimuladorResponse(List<EstudianteResponse> estudiantes, long aprobados, long reprobados) {}
