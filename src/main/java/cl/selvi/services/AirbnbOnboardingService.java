package cl.selvi.services;

import cl.selvi.domain.AirbnbPropiedad;
import cl.selvi.domain.Usuario;
import cl.selvi.repository.AirbnbPropiedadRepository;
import cl.selvi.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AirbnbOnboardingService {
    
    private final UsuarioRepository usuarioRepository;
    private final AirbnbPropiedadRepository propiedadRepository;
    private final ICalSyncService iCalSyncService;
    
    public String generarInstruccionesParaHost(String usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        return """
                🏠 CÓMO CONFIGURAR TU LISTING EN SELVI
                
                1️⃣ OBTENER URL iCAL DE AIRBNB:
                • Ir a tu calendario en Airbnb
                • Clic en "Disponibilidad" → "Sincronizar calendario"
                • Copiar la URL que termina en .ics
                
                2️⃣ REGISTRAR EN SELVI:
                • Usar endpoint: POST /api/airbnb/registrar-listing
                • Incluir: nombre, dirección, iCal URL, instrucciones
                
                3️⃣ CONFIGURACIÓN AUTOMÁTICA:
                • Sistema sincroniza cada 30 minutos
                • Detecta nuevas reservas automáticamente
                • Programa limpiezas entre huéspedes
                
                4️⃣ INFORMACIÓN REQUERIDA:
                • ID del listing (ej: 12345678)
                • Código de acceso al departamento
                • Instrucciones especiales de limpieza
                • Tu teléfono de emergencia
                
                ✅ Una vez configurado, TODO es automático!
                """;
    }
    
    public Map<String, Object> validarConfiguracionListing(AirbnbPropiedad propiedad) {
        boolean configuracionCompleta = true;
        StringBuilder errores = new StringBuilder();
        
        if (propiedad.getIcalUrl() == null || propiedad.getIcalUrl().isEmpty()) {
            configuracionCompleta = false;
            errores.append("- Falta URL iCal de Airbnb\n");
        }
        
        if (propiedad.getAirbnbListingId() == null || propiedad.getAirbnbListingId().isEmpty()) {
            configuracionCompleta = false;
            errores.append("- Falta ID del listing de Airbnb\n");
        }
        
        if (propiedad.getDireccion() == null || propiedad.getDireccion().isEmpty()) {
            configuracionCompleta = false;
            errores.append("- Falta dirección completa\n");
        }
        
        if (propiedad.getCodigoAcceso() == null || propiedad.getCodigoAcceso().isEmpty()) {
            configuracionCompleta = false;
            errores.append("- Falta código de acceso al departamento\n");
        }
        
        return Map.of(
            "configuracionCompleta", configuracionCompleta,
            "errores", errores.toString(),
            "estado", configuracionCompleta ? "LISTO PARA AUTOMATIZACIÓN" : "REQUIERE CONFIGURACIÓN"
        );
    }
    
    public void testearSincronizacion(String propiedadId) {
        AirbnbPropiedad propiedad = propiedadRepository.findById(propiedadId)
                .orElseThrow(() -> new RuntimeException("Propiedad no encontrada"));
        
        try {
            iCalSyncService.sincronizarCalendario(propiedad);
            System.out.println("✅ Sincronización exitosa para listing: " + propiedad.getAirbnbListingId());
        } catch (Exception e) {
            System.err.println("❌ Error en sincronización: " + e.getMessage());
            throw new RuntimeException("Error al sincronizar calendario: " + e.getMessage());
        }
    }
}