package com.veganwaxstudio.controller;

import com.veganwaxstudio.entity.DetalleVenta;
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

// Controlador que expone los endpoints para gestionar las ventas y sus detalles.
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

    // Consulta los detalles incluidos en una venta.
    @GetMapping("/{id}/detalles")
    public ResponseEntity<?> consultarDetalles(@PathVariable Long id) {

        try {
            List<DetalleVentaRespuesta> detalles = ventaService
                    .consultarDetalles(id)
                    .stream()
                    .map(this::convertirDetalleARespuesta)
                    .toList();

            return ResponseEntity.ok(detalles);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    // Añade un producto a una venta en borrador.
    @PostMapping("/{id}/detalles/productos")
    public ResponseEntity<?> agregarProducto(
            @PathVariable Long id,
            @RequestBody ProductoDetalleSolicitud solicitud,
            HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String perfil = (String) session.getAttribute("perfil");

        if (usuarioId == null || perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se ha podido identificar al usuario autenticado.");
        }

        if (solicitud == null
                || solicitud.productoId() == null
                || solicitud.cantidad() == null) {
            return ResponseEntity.badRequest()
                    .body("Debe indicar el producto y la cantidad.");
        }

        try {
            DetalleVenta detalle = ventaService.agregarProducto(
                    id,
                    solicitud.productoId(),
                    solicitud.cantidad(),
                    usuarioId,
                    perfil
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertirDetalleARespuesta(detalle));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // Añade un servicio de depilación a una venta en borrador.
    @PostMapping("/{id}/detalles/servicios")
    public ResponseEntity<?> agregarServicio(
            @PathVariable Long id,
            @RequestBody ServicioDetalleSolicitud solicitud,
            HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String perfil = (String) session.getAttribute("perfil");

        if (usuarioId == null || perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se ha podido identificar al usuario autenticado.");
        }

        if (solicitud == null
                || solicitud.servicioId() == null
                || solicitud.cantidad() == null) {
            return ResponseEntity.badRequest()
                    .body("Debe indicar el servicio y la cantidad.");
        }

        try {
            DetalleVenta detalle = ventaService.agregarServicio(
                    id,
                    solicitud.servicioId(),
                    solicitud.cantidad(),
                    usuarioId,
                    perfil
            );

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(convertirDetalleARespuesta(detalle));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // Modifica la cantidad de un concepto incluido en una venta.
    @PutMapping("/{id}/detalles/{detalleId}")
    public ResponseEntity<?> modificarCantidadDetalle(
            @PathVariable Long id,
            @PathVariable Long detalleId,
            @RequestBody CantidadDetalleSolicitud solicitud,
            HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String perfil = (String) session.getAttribute("perfil");

        if (usuarioId == null || perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se ha podido identificar al usuario autenticado.");
        }

        if (solicitud == null || solicitud.cantidad() == null) {
            return ResponseEntity.badRequest()
                    .body("Debe indicar la nueva cantidad.");
        }

        try {
            DetalleVenta detalle = ventaService.modificarCantidadDetalle(
                    id,
                    detalleId,
                    solicitud.cantidad(),
                    usuarioId,
                    perfil
            );

            return ResponseEntity.ok(convertirDetalleARespuesta(detalle));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }

    // Elimina un concepto de una venta en borrador.
    @DeleteMapping("/{id}/detalles/{detalleId}")
    public ResponseEntity<?> eliminarDetalle(
            @PathVariable Long id,
            @PathVariable Long detalleId,
            HttpSession session) {

        Long usuarioId = (Long) session.getAttribute("usuarioId");
        String perfil = (String) session.getAttribute("perfil");

        if (usuarioId == null || perfil == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("No se ha podido identificar al usuario autenticado.");
        }

        try {
            ventaService.eliminarDetalle(
                    id,
                    detalleId,
                    usuarioId,
                    perfil
            );

            return ResponseEntity.noContent().build();

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(e.getMessage());

        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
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

    // Convierte un detalle de venta en un objeto seguro para devolver en JSON.
    private DetalleVentaRespuesta convertirDetalleARespuesta(
            DetalleVenta detalle) {

        if (detalle.getProducto() != null) {
            return new DetalleVentaRespuesta(
                    detalle.getId(),
                    "PRODUCTO",
                    detalle.getProducto().getId(),
                    detalle.getProducto().getNombre(),
                    detalle.getProducto().getCodigoReferencia(),
                    null,
                    detalle.getCantidad(),
                    detalle.getPrecioUnitario(),
                    detalle.getSubtotal()
            );
        }

        return new DetalleVentaRespuesta(
                detalle.getId(),
                "SERVICIO",
                detalle.getServicioDepilacion().getId(),
                detalle.getServicioDepilacion().getNombre(),
                null,
                detalle.getServicioDepilacion().getGenero().name(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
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

    // Datos necesarios para añadir un producto a una venta.
    public record ProductoDetalleSolicitud(
            Long productoId,
            Integer cantidad) {
    }

    // Datos necesarios para añadir un servicio a una venta.
    public record ServicioDetalleSolicitud(
            Long servicioId,
            Integer cantidad) {
    }

    // Datos necesarios para modificar la cantidad de un detalle.
    public record CantidadDetalleSolicitud(
            Integer cantidad) {
    }

    // Representa un concepto incluido en una venta.
    public record DetalleVentaRespuesta(
            Long id,
            String tipoConcepto,
            Long conceptoId,
            String nombreConcepto,
            String codigoReferencia,
            String genero,
            Integer cantidad,
            BigDecimal precioUnitario,
            BigDecimal subtotal) {
    }
}