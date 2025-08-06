package cl.selvi.services;

import cl.selvi.domain.Proveedor;
import cl.selvi.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeolocationService {
    
    private final ProveedorRepository proveedorRepository;
    
    public double calcularDistancia(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radio de la Tierra en km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    public List<Proveedor> buscarProveedoresCercanos(double latitud, double longitud, int radioKm) {
        List<Proveedor> todosProveedores = proveedorRepository.findAll();
        
        return todosProveedores.stream()
                .filter(p -> p.getLatitud() != null && p.getLongitud() != null)
                .filter(p -> {
                    double distancia = calcularDistancia(latitud, longitud, p.getLatitud(), p.getLongitud());
                    return distancia <= Math.min(radioKm, p.getRadioServicioKm());
                })
                .collect(Collectors.toList());
    }
    
    public Double calcularCostoTraslado(String comunaOrigen, String comunaDestino) {
        // Lógica simplificada para costo de traslado entre comunas
        if (comunaOrigen.equals(comunaDestino)) {
            return 0.0;
        }
        
        // Comunas premium (Las Condes, Vitacura, etc.) tienen recargo
        List<String> comunasPremium = List.of("Las Condes", "Vitacura", "Providencia", "Ñuñoa");
        
        if (comunasPremium.contains(comunaDestino)) {
            return 3000.0; // $3.000 recargo
        }
        
        return 1500.0; // $1.500 recargo estándar
    }
}