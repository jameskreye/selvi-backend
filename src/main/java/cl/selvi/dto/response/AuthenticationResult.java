package cl.selvi.dto.response;

import cl.selvi.domain.Usuario;
import cl.selvi.domain.Proveedor;
import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class AuthenticationResult {
    private String token;
    private Object user; // Usuario o Proveedor
    private String userType;
    private String referralCode;
    
    public static AuthenticationResult forUser(String token, Usuario usuario, String referralCode) {
        return new AuthenticationResult(token, usuario, "USUARIO", referralCode);
    }
    
    public static AuthenticationResult forProvider(String token, Proveedor proveedor) {
        return new AuthenticationResult(token, proveedor, "PROVEEDOR", null);
    }
}