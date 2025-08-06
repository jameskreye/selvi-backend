package cl.selvi.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO PARA REGISTRO DE USUARIO
 * - Incluye todos los campos de Usuario
 * - Agrega campo específico para código de referido
 * - Validaciones incluidas
 */
@Data
public class UsuarioRegistroRequest {
    @NotBlank(message = "Nombre es requerido")
    private String nombre;
    
    @Email(message = "Email debe ser válido")
    @NotBlank(message = "Email es requerido")
    private String email;
    
    @Size(min = 6, message = "Password debe tener al menos 6 caracteres")
    @NotBlank(message = "Password es requerido")
    private String password;
    
    private String telefono;
    private String direccion;
    private String comuna;
    private String region;
    
    // Campo específico para referidos
    private String codigoReferido;
}