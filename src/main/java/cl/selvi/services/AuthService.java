package cl.selvi.services;

import cl.selvi.auth.JwtUtil;
import cl.selvi.domain.Usuario;
import cl.selvi.domain.Proveedor;
import cl.selvi.dto.response.AuthenticationResult;
import cl.selvi.exception.EmailAlreadyExistsException;
import cl.selvi.exception.InvalidCredentialsException;
import cl.selvi.repository.UsuarioRepository;
import cl.selvi.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UsuarioRepository usuarioRepository;
    private final ProveedorRepository proveedorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ReferidoService referidoService;
    
    public AuthenticationResult registrarUsuario(Usuario usuario, String codigoReferido) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new EmailAlreadyExistsException(usuario.getEmail());
        }
        
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        
        // Generar código de referido personal
        String miCodigo = referidoService.generarCodigoReferido(usuario.getNombre());
        usuario.setMiCodigoReferido(miCodigo);
        usuario.setCodigoReferido(codigoReferido);
        
        Usuario saved = usuarioRepository.save(usuario);
        
        // Procesar referido si existe
        if (codigoReferido != null && !codigoReferido.isEmpty()) {
            referidoService.procesarReferido(saved.getId(), codigoReferido);
        }
        
        String token = jwtUtil.generateToken(saved.getEmail(), "USUARIO");
        
        return AuthenticationResult.forUser(token, saved, miCodigo);
    }
    
    public AuthenticationResult registrarProveedor(Proveedor proveedor) {
        if (proveedorRepository.existsByEmail(proveedor.getEmail())) {
            throw new EmailAlreadyExistsException(proveedor.getEmail());
        }
        
        proveedor.setPassword(passwordEncoder.encode(proveedor.getPassword()));
        Proveedor saved = proveedorRepository.save(proveedor);
        
        String token = jwtUtil.generateToken(saved.getEmail(), "PROVEEDOR");
        
        return AuthenticationResult.forProvider(token, saved);
    }
    
    public AuthenticationResult login(String email, String password) {
        Optional<Usuario> usuario = usuarioRepository.findByEmail(email);
        if (usuario.isPresent() && passwordEncoder.matches(password, usuario.get().getPassword())) {
            String token = jwtUtil.generateToken(email, "USUARIO");
            return AuthenticationResult.forUser(token, usuario.get(), null);
        }
        
        Optional<Proveedor> proveedor = proveedorRepository.findByEmail(email);
        if (proveedor.isPresent() && passwordEncoder.matches(password, proveedor.get().getPassword())) {
            String token = jwtUtil.generateToken(email, "PROVEEDOR");
            return AuthenticationResult.forProvider(token, proveedor.get());
        }
        
        throw new InvalidCredentialsException();
    }
}