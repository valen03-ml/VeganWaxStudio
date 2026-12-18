package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.ServicioDepilacion;
import com.veganwaxstudio.repository.ServicioDepilacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Servicio que contiene la lógica de gestión de servicios de depilación.
@Service
public class ServicioDepilacionService {

    private final ServicioDepilacionRepository servicioRepository;

    // Constructor para inyectar el repositorio.
    public ServicioDepilacionService(
            ServicioDepilacionRepository servicioRepository) {
        this.servicioRepository = servicioRepository;
    }

    // Registra un nuevo servicio comprobando que no esté duplicado.
    @Transactional
    public ServicioDepilacion registrar(ServicioDepilacion servicio) {

        String nombre = servicio.getNombre().trim();

        if (servicioRepository.existsByNombreIgnoreCaseAndGenero(
                nombre, servicio.getGenero())) {
            throw new IllegalArgumentException(
                    "Ya existe un servicio con ese nombre y género"
            );
        }

        servicio.setNombre(nombre);
        servicio.setActivo(true);

        return servicioRepository.save(servicio);
    }

    // Consulta todos los servicios, tanto activos como inactivos.
    @Transactional(readOnly = true)
    public List<ServicioDepilacion> consultarTodos() {
        return servicioRepository.findAll();
    }

    // Consulta únicamente los servicios activos.
    @Transactional(readOnly = true)
    public List<ServicioDepilacion> consultarActivos() {
        return servicioRepository.findAll().stream()
                .filter(ServicioDepilacion::getActivo)
                .toList();
    }

    // Modifica los datos de un servicio existente.
    @Transactional
    public ServicioDepilacion modificar(
            Long id, ServicioDepilacion datosNuevos) {

        ServicioDepilacion servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un servicio con ese identificador"
                ));

        String nombre = datosNuevos.getNombre().trim();

        ServicioDepilacion existente = servicioRepository
                .findByNombreIgnoreCaseAndGenero(
                        nombre, datosNuevos.getGenero())
                .orElse(null);

        if (existente != null && !existente.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "Ya existe otro servicio con ese nombre y género"
            );
        }

        servicio.setNombre(nombre);
        servicio.setDescripcion(datosNuevos.getDescripcion().trim());
        servicio.setGenero(datosNuevos.getGenero());
        servicio.setPrecio(datosNuevos.getPrecio());
        servicio.setDuracionMinutos(datosNuevos.getDuracionMinutos());

        return servicioRepository.save(servicio);
    }

    // Desactiva un servicio sin eliminarlo de la base de datos.
    @Transactional
    public ServicioDepilacion desactivar(Long id) {

        ServicioDepilacion servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un servicio con ese identificador"
                ));

        if (!servicio.getActivo()) {
            throw new IllegalArgumentException(
                    "El servicio ya está desactivado"
            );
        }

        servicio.setActivo(false);

        return servicioRepository.save(servicio);
    }

    // Reactiva un servicio previamente desactivado.
    @Transactional
    public ServicioDepilacion reactivar(Long id) {

        ServicioDepilacion servicio = servicioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un servicio con ese identificador"
                ));

        if (servicio.getActivo()) {
            throw new IllegalArgumentException(
                    "El servicio ya está activo"
            );
        }

        servicio.setActivo(true);

        return servicioRepository.save(servicio);
    }
}
