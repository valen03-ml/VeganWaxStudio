package com.veganwaxstudio.controller;

import com.veganwaxstudio.entity.ServicioDepilacion;
import com.veganwaxstudio.service.ServicioDepilacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controlador que expone los endpoints para gestionar servicios de depilación.
@RestController
@RequestMapping("/api/servicios-depilacion")
public class ServicioDepilacionController {

    // Servicio encargado de ejecutar las operaciones de gestión.
    private final ServicioDepilacionService servicioService;

    // Constructor para inyectar el servicio.
    public ServicioDepilacionController(
            ServicioDepilacionService servicioService) {
        this.servicioService = servicioService;
    }

    // Registra un nuevo servicio mediante una petición POST.
    @PostMapping
    public ResponseEntity<?> registrar(
            @Valid @RequestBody ServicioDepilacion servicio) {

        try {
            // Envía el servicio al componente encargado de validar y guardar sus datos.
            ServicioDepilacion nuevo = servicioService.registrar(servicio);

            // Devuelve HTTP 201 (Created) si el registro se realiza correctamente.
            return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);

        } catch (IllegalArgumentException e) {

            // Devuelve HTTP 409 (Conflict) si el servicio ya está registrado.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Consulta todos los servicios registrados, activos e inactivos.
    @GetMapping
    public ResponseEntity<List<ServicioDepilacion>> consultarTodos() {

        // Recupera todos los servicios almacenados en la base de datos.
        List<ServicioDepilacion> servicios = servicioService.consultarTodos();

        // Devuelve HTTP 200 (OK) con el listado de servicios.
        return ResponseEntity.ok(servicios);
    }

    // Consulta únicamente los servicios que están activos.
    @GetMapping("/activos")
    public ResponseEntity<List<ServicioDepilacion>> consultarActivos() {

        // Recupera los servicios disponibles para su utilización.
        List<ServicioDepilacion> servicios = servicioService.consultarActivos();

        // Devuelve HTTP 200 (OK) con el listado de servicios activos.
        return ResponseEntity.ok(servicios);
    }

    // Modifica un servicio existente mediante una petición PUT.
    @PutMapping("/{id}")
    public ResponseEntity<?> modificar(
            @PathVariable Long id,
            @Valid @RequestBody ServicioDepilacion datosNuevos) {

        try {
            // Envía el identificador y los nuevos datos al servicio.
            ServicioDepilacion modificado =
                    servicioService.modificar(id, datosNuevos);

            // Devuelve HTTP 200 (OK) con el servicio modificado.
            return ResponseEntity.ok(modificado);

        } catch (IllegalArgumentException e) {

            // Devuelve HTTP 409 (Conflict) si el servicio no existe
            // o si hay otro servicio con el mismo nombre y género.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Desactiva un servicio mediante una petición PATCH.
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<?> desactivar(@PathVariable Long id) {

        try {
            // Envía el identificador para desactivar el servicio.
            ServicioDepilacion desactivado =
                    servicioService.desactivar(id);

            // Devuelve HTTP 200 (OK) con el servicio desactivado.
            return ResponseEntity.ok(desactivado);

        } catch (IllegalArgumentException e) {

            // Devuelve HTTP 409 (Conflict) si no existe o ya está desactivado.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Reactiva un servicio mediante una petición PATCH.
    @PatchMapping("/{id}/reactivar")
    public ResponseEntity<?> reactivar(@PathVariable Long id) {

        try {
            // Envía el identificador para reactivar el servicio.
            ServicioDepilacion reactivado =
                    servicioService.reactivar(id);

            // Devuelve HTTP 200 (OK) con el servicio reactivado.
            return ResponseEntity.ok(reactivado);

        } catch (IllegalArgumentException e) {

            // Devuelve HTTP 409 (Conflict) si no existe o ya está activo.
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }
}
