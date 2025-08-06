package cl.selvi.exception;

public class PaymentException extends RuntimeException {
    public PaymentException(String message) {
        super("Error en el procesamiento del pago: " + message);
    }
    
    public PaymentException(String message, Throwable cause) {
        super("Error en el procesamiento del pago: " + message, cause);
    }
}