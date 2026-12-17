package com.veganwaxstudio.controller;

import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.Venta;
import com.veganwaxstudio.service.VentaService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Controlador que expone los endpoints para gestionar las ventas.
@RestController
@RequestMapping("/api/ventas")
public class VentaController {

    private final VentaService ventaService;

    // Constructor para inyectar el servicio.
    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    // Registra una nueva venta en estado BORRADOR.
    @PostMapping
    public ResponseEntity<?> registrar(HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");

        if (usuarioId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se ha podido identificar al usuario autenticado.");
        }

        try {
            Venta nueva = ventaService.registrarVenta(usuarioId);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertirARespuesta(nueva));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());
        }
    }

    // Consulta todas las ventas registradas.
    @GetMapping
    public ResponseEntity<List<VentaRespuesta>> consultarTodas() {

        List<VentaRespuesta> ventas = ventaService.consultarTodas()
                .stream()
                .map(this::convertirARespuesta)
                .toList();

        return ResponseEntity.ok(ventas);
    }

    // Consulta una venta por su identificador.
    @GetMapping("/{id}")
    public ResponseEntity<?> consultarPorId(@PathVariable Long id) {

        try {
            Venta venta = ventaService.consultarVenta(id);

            return ResponseEntity.ok(convertirARespuesta(venta));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Consulta las ventas registradas por un usuario.
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<VentaRespuesta>> consultarPorUsuario(
            @PathVariable Long usuarioId) {

        List<VentaRespuesta> ventas = ventaService
                .consultarPorUsuario(usuarioId)
                .stream()
                .map(this::convertirARespuesta)
                .toList();

        return ResponseEntity.ok(ventas);
    }

    // Consulta las ventas según su estado.
    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> consultarPorEstado(
            @PathVariable String estado) {

        try {
            EstadoVenta estadoVenta =
                    EstadoVenta.valueOf(estado.toUpperCase());

            List<VentaRespuesta> ventas = ventaService
                    .consultarPorEstado(estadoVenta)
                    .stream()
                    .map(this::convertirARespuesta)
                    .toList();

            return ResponseEntity.ok(ventas);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body("El estado de venta indicado no es válido.");
        }
    }

    // Elimina una venta únicamente si está en borrador y el perfil tiene permiso.
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarBorrador(
            @PathVariable Long id,
            HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String perfil = (String) session.getAttribute("perfil");

        if (usuarioId == null || perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se ha podido identificar al usuario autenticado.");
        }

        try {
            ventaService.eliminarBorrador(id, usuarioId, perfil);

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // Convierte la entidad Venta en un objeto seguro para devolver en JSON.
    private VentaRespuesta convertirARespuesta(Venta venta) {

        return new VentaRespuesta(
                venta.getId(),
                venta.getFechaVenta(),
                venta.getUsuario().getId(),
                venta.getUsuario().getNombreCompleto(),
                venta.getImporteTotal(),
                venta.getEstado()
        );
    }

    // Representa los datos de una venta que devuelve la API.
    public record VentaRespuesta(
            Long id,
            LocalDateTime fechaVenta,
            Long usuarioId,
            String nombreUsuario,
            BigDecimal importeTotal,
            EstadoVenta estado) {
    }
}