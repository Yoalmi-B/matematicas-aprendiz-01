package co.sena.adso.simulador.exception;
public class SimuladorException extends RuntimeException {
    private final int status; private final String codigo;
    public SimuladorException(int status, String codigo, String mensaje) { super(mensaje); this.status=status; this.codigo=codigo; }
    public int getStatus() { return status; } public String getCodigo() { return codigo; }
}
