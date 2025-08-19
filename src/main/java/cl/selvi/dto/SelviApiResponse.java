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
public class SelviApiResponse<T> {
    private boolean success;
    private String mensaje;
    private T data;
    private String error;
    
    // Métodos estáticos para crear respuestas
    public static <T> SelviApiResponse<T> success(String mensaje, T data) {
        return new SelviApiResponse<>(true, mensaje, data, null);
    }
    public static <T> SelviApiResponse<T> success(T data) {
        return new SelviApiResponse<>(true, null, data, null);
    }
    
    public static <T> SelviApiResponse<T> success(String mensaje) {
        return new SelviApiResponse<>(true, mensaje, null, null);
    }
    
    public static <T> SelviApiResponse<T> error(String error) {
        return new SelviApiResponse<>(false, null, null, error);
    }
    
    public static <T> SelviApiResponse<T> error(String error, T data) {
        return new SelviApiResponse<>(false, null, data, error);
    }
}