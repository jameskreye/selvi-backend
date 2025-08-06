package cl.selvi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * RESPUESTA ESTÁNDAR DE LA API
 * - Estructura consistente para todas las respuestas
 * - Incluye mensaje, datos y estado
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String mensaje;
    private T data;
    private String error;
    
    // Métodos estáticos para crear respuestas
    public static <T> ApiResponse<T> success(String mensaje, T data) {
        return new ApiResponse<>(true, mensaje, data, null);
    }
    
    public static <T> ApiResponse<T> success(String mensaje) {
        return new ApiResponse<>(true, mensaje, null, null);
    }
    
    public static <T> ApiResponse<T> error(String error) {
        return new ApiResponse<>(false, null, null, error);
    }
    
    public static <T> ApiResponse<T> error(String error, T data) {
        return new ApiResponse<>(false, null, data, error);
    }
}