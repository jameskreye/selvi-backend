package cl.selvi.controller;

import cl.selvi.domain.Usuario;
import cl.selvi.domain.Proveedor;
import cl.selvi.dto.ApiResponse;
import cl.selvi.dto.AuthResponse;
import cl.selvi.dto.UsuarioRegistroRequest;
import cl.selvi.dto.LoginRequest;
import cl.selvi.dto.response.AuthenticationResult;
import cl.selvi.services.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/usuario/registro")
    public ResponseEntity<ApiResponse<AuthResponse>> registrarUsuario(@Valid @RequestBody UsuarioRegistroRequest request) {
        try {
            // Convertir DTO a entidad Usuario
            Usuario usuario = new Usuario();
            usuario.setNombre(request.getNombre());
            usuario.setEmail(request.getEmail());
            usuario.setPassword(request.getPassword());
            usuario.setTelefono(request.getTelefono());
            usuario.setDireccion(request.getDireccion());
            usuario.setComuna(request.getComuna());
            usuario.setRegion(request.getRegion());
            
            AuthenticationResult result = authService.registrarUsuario(usuario, request.getCodigoReferido());
            AuthResponse response = AuthResponse.usuario(
                result.getToken(),
                (Usuario) result.getUser(),
                result.getReferralCode()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Usuario registrado exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/proveedor/registro")
    public ResponseEntity<ApiResponse<AuthResponse>> registrarProveedor(@Valid @RequestBody Proveedor proveedor) {
        try {
            AuthenticationResult result = authService.registrarProveedor(proveedor);
            AuthResponse response = AuthResponse.proveedor(
                result.getToken(),
                (Proveedor) result.getUser()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Proveedor registrado exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthenticationResult result = authService.login(request.getEmail(), request.getPassword());
            
            AuthResponse response;
            
            if ("USUARIO".equals(result.getUserType())) {
                response = AuthResponse.usuario(
                    result.getToken(),
                    (Usuario) result.getUser(),
                    result.getReferralCode()
                );
            } else {
                response = AuthResponse.proveedor(
                    result.getToken(),
                    (Proveedor) result.getUser()
                );
            }
            
            return ResponseEntity.ok(ApiResponse.success("Login exitoso", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}