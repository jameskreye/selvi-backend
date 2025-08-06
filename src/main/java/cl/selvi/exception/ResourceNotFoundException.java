package cl.selvi.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " con ID " + id + " no encontrado");
    }
    
    public ResourceNotFoundException(String resource, String identifier) {
        super(resource + " con identificador " + identifier + " no encontrado");
    }
}