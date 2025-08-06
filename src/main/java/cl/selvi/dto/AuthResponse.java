package cl.selvi.dto;

import cl.selvi.domain.Usuario;
import cl.selvi.domain.Proveedor;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private Object usuario; // Usuario o Proveedor
    private String codigoReferido;
    private String tipoUsuario;
    
    public static AuthResponse usuario(String token, Usuario usuario, String codigoReferido) {
        return new AuthResponse(token, usuario, codigoReferido, "USUARIO");
    }
    
    public static AuthResponse proveedor(String token, Proveedor proveedor) {
        return new AuthResponse(token, proveedor, null, "PROVEEDOR");
    }
}