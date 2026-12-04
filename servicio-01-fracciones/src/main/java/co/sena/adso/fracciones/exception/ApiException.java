package co.sena.adso.fracciones.exception;
public class ApiException extends RuntimeException {
    private final String codigo;
    public ApiException(String codigo, String mensaje) { super(mensaje); this.codigo = codigo; }
    public String getCodigo() { return codigo; }
}
