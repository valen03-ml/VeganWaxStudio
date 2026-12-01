package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.Genero;
import com.veganwaxstudio.entity.ServicioDepilacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServicioDepilacionRepository
        extends JpaRepository<ServicioDepilacion, Long> {

    // Comprueba si existe un servicio con el mismo nombre y género.
    boolean existsByNombreIgnoreCaseAndGenero(String nombre, Genero genero);

    // Busca un servicio por su nombre y género.
    Optional<ServicioDepilacion> findByNombreIgnoreCaseAndGenero(
            String nombre, Genero genero);
}
