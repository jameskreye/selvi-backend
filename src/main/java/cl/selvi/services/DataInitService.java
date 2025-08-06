package cl.selvi.services;

import cl.selvi.domain.Servicio;
import cl.selvi.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class DataInitService implements CommandLineRunner {
    
    private final ServicioRepository servicioRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Los servicios se inicializan automáticamente con data.sql
        System.out.println("Total servicios en BD: " + servicioRepository.count());
    }
    
    private void inicializarServicios() {
        // Servicios de Limpieza
        Servicio limpiezaHogar = new Servicio();
        limpiezaHogar.setNombre("Limpieza de Hogar");
        limpiezaHogar.setDescripcion("Limpieza completa de casa o departamento");
        limpiezaHogar.setCategoria(Servicio.CategoriaServicio.LIMPIEZA);
        limpiezaHogar.setTipoPrecio(Servicio.TipoPrecio.POR_HORA);
        limpiezaHogar.setPrecioBase(8000.0);
        limpiezaHogar.setUnidad("hora");
        
        Servicio limpiezaOficina = new Servicio();
        limpiezaOficina.setNombre("Limpieza de Oficina");
        limpiezaOficina.setDescripcion("Limpieza de espacios de trabajo");
        limpiezaOficina.setCategoria(Servicio.CategoriaServicio.LIMPIEZA);
        limpiezaOficina.setTipoPrecio(Servicio.TipoPrecio.PRECIO_FIJO);
        limpiezaOficina.setPrecioBase(25000.0);
        limpiezaOficina.setUnidad("oficina");
        
        // Servicios de Babysitting
        Servicio cuidadoNinos = new Servicio();
        cuidadoNinos.setNombre("Cuidado de Niños");
        cuidadoNinos.setDescripcion("Cuidado profesional de niños en el hogar");
        cuidadoNinos.setCategoria(Servicio.CategoriaServicio.BABYSITTING);
        cuidadoNinos.setTipoPrecio(Servicio.TipoPrecio.POR_HORA);
        cuidadoNinos.setPrecioBase(6000.0);
        cuidadoNinos.setUnidad("hora");
        
        // Servicios de Jardinería
        Servicio mantenimientoJardin = new Servicio();
        mantenimientoJardin.setNombre("Mantenimiento de Jardín");
        mantenimientoJardin.setDescripcion("Poda, riego y mantenimiento general");
        mantenimientoJardin.setCategoria(Servicio.CategoriaServicio.JARDINERIA);
        mantenimientoJardin.setTipoPrecio(Servicio.TipoPrecio.POR_HORA);
        mantenimientoJardin.setPrecioBase(7000.0);
        mantenimientoJardin.setUnidad("hora");
        
        servicioRepository.saveAll(Arrays.asList(
            limpiezaHogar, limpiezaOficina, cuidadoNinos, mantenimientoJardin
        ));
        
        System.out.println("Servicios iniciales creados exitosamente");
    }
}