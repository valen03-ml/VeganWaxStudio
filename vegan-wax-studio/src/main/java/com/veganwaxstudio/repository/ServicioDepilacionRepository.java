package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.Genero;
import com.veganwaxstudio.entity.ServicioDepilacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

// Repositorio encargado de realizar las operaciones de acceso a datos de los servicios de depilación.
public interface ServicioDepilacionRepository
        extends JpaRepository<ServicioDepilacion, Long> {

    // Comprueba si existe un servicio con el mismo nombre y género.
    boolean existsByNombreIgnoreCaseAndGenero(String nombre, Genero genero);

    // Busca un servicio por su nombre y género.
    Optional<ServicioDepilacion> findByNombreIgnoreCaseAndGenero(
            String nombre, Genero genero);

    // Consulta todos los servicios de depilación activos.
    List<ServicioDepilacion> findByActivoTrue();
}
