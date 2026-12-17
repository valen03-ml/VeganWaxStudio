package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.DetalleVenta;
import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.Producto;
import com.veganwaxstudio.entity.ServicioDepilacion;
import com.veganwaxstudio.entity.Usuario;
import com.veganwaxstudio.entity.Venta;

import com.veganwaxstudio.repository.DetalleVentaRepository;
import com.veganwaxstudio.repository.ProductoRepository;
import com.veganwaxstudio.repository.ServicioDepilacionRepository;
import com.veganwaxstudio.repository.UsuarioRepository;
import com.veganwaxstudio.repository.VentaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

// Gestiona la lógica de negocio de las ventas.
@Service
@Transactional
public class VentaService {

    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;
    private final ServicioDepilacionRepository servicioDepilacionRepository;

    // Constructor con las dependencias necesarias.
    public VentaService(
            VentaRepository ventaRepository,
            UsuarioRepository usuarioRepository,
            DetalleVentaRepository detalleVentaRepository,
            ProductoRepository productoRepository,
            ServicioDepilacionRepository servicioDepilacionRepository) {

        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
        this.detalleVentaRepository = detalleVentaRepository;
        this.productoRepository = productoRepository;
        this.servicioDepilacionRepository = servicioDepilacionRepository;
    }

    // Registra una nueva venta en estado BORRADOR.
    public Venta registrarVenta(Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("El usuario no existe."));

        // Comprueba que el usuario esté activo.
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "No se puede registrar una venta con un usuario inactivo.");
        }

        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setEstado(EstadoVenta.BORRADOR);

        return ventaRepository.save(venta);
    }

    // Consulta una venta por su identificador, incluyendo sus datos de usuario.
    @Transactional(readOnly = true)
    public Venta consultarVenta(Long ventaId) {

        return ventaRepository.findByIdConUsuario(ventaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("La venta no existe."));
    }

    // Consulta todas las ventas registradas, incluyendo sus datos de usuario.
    @Transactional(readOnly = true)
    public List<Venta> consultarTodas() {
        return ventaRepository.findAllConUsuario();
    }

    // Consulta las ventas registradas por un usuario.
    @Transactional(readOnly = true)
    public List<Venta> consultarPorUsuario(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    // Consulta las ventas según su estado.
    @Transactional(readOnly = true)
    public List<Venta> consultarPorEstado(EstadoVenta estado) {
        return ventaRepository.findByEstado(estado);
    }

    // Añade un producto a una venta en borrador.
    public DetalleVenta agregarProducto(
            Long ventaId,
            Long productoId,
            Integer cantidad,
            Long usuarioAutenticadoId,
            String perfil) {

        validarCantidad(cantidad);

        Venta venta = obtenerVentaEditable(
                ventaId, usuarioAutenticadoId, perfil);

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("El producto no existe."));

        // Comprueba que el producto esté activo.
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new IllegalArgumentException(
                    "No se pueden añadir productos inactivos a una venta.");
        }

        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(producto.getPrecioVenta());

        // Calcula el subtotal del detalle.
        detalle.setSubtotal(calcularSubtotal(
                detalle.getPrecioUnitario(), cantidad));

        venta.agregarDetalle(detalle);

        // Recalcula el importe total de la venta.
        recalcularImporteTotal(venta);

        // Guarda la venta y sincroniza los detalles con la base de datos.
        ventaRepository.saveAndFlush(venta);

        return detalle;
    }

    // Añade un servicio de depilación a una venta en borrador.
    public DetalleVenta agregarServicio(
            Long ventaId,
            Long servicioId,
            Integer cantidad,
            Long usuarioAutenticadoId,
            String perfil) {

        validarCantidad(cantidad);

        Venta venta = obtenerVentaEditable(
                ventaId, usuarioAutenticadoId, perfil);

        ServicioDepilacion servicio =
                servicioDepilacionRepository.findById(servicioId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El servicio de depilación no existe."));

        // Comprueba que el servicio esté activo.
        if (!Boolean.TRUE.equals(servicio.getActivo())) {
            throw new IllegalArgumentException(
                    "No se pueden añadir servicios inactivos a una venta.");
        }

        DetalleVenta detalle = new DetalleVenta();
        detalle.setServicioDepilacion(servicio);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(servicio.getPrecio());

        // Calcula el subtotal del detalle.
        detalle.setSubtotal(calcularSubtotal(
                detalle.getPrecioUnitario(), cantidad));

        venta.agregarDetalle(detalle);

        // Recalcula el importe total de la venta.
        recalcularImporteTotal(venta);

        // Guarda la venta y sincroniza los detalles con la base de datos.
        ventaRepository.saveAndFlush(venta);

        return detalle;
    }

    // Consulta los detalles asociados a una venta.
    @Transactional(readOnly = true)
    public List<DetalleVenta> consultarDetalles(Long ventaId) {

        // Comprueba que la venta exista.
        consultarVenta(ventaId);

        return detalleVentaRepository.findByVentaId(ventaId);
    }

    // Modifica la cantidad de un detalle de venta.
    public DetalleVenta modificarCantidadDetalle(
            Long ventaId,
            Long detalleId,
            Integer nuevaCantidad,
            Long usuarioAutenticadoId,
            String perfil) {

        validarCantidad(nuevaCantidad);

        Venta venta = obtenerVentaEditable(
                ventaId, usuarioAutenticadoId, perfil);

        DetalleVenta detalle = detalleVentaRepository.findById(detalleId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El detalle de venta no existe."));

        // Comprueba que el detalle pertenezca a la venta indicada.
        if (!Objects.equals(detalle.getVenta().getId(), ventaId)) {
            throw new IllegalArgumentException(
                    "El detalle no pertenece a esta venta.");
        }

        // Comprueba que el concepto siga activo.
        if (detalle.getProducto() != null
                && !Boolean.TRUE.equals(detalle.getProducto().getActivo())) {
            throw new IllegalArgumentException(
                    "No se puede modificar un detalle de un producto inactivo.");
        }

        if (detalle.getServicioDepilacion() != null
                && !Boolean.TRUE.equals(
                        detalle.getServicioDepilacion().getActivo())) {
            throw new IllegalArgumentException(
                    "No se puede modificar un detalle de un servicio inactivo.");
        }

        detalle.setCantidad(nuevaCantidad);

        // Recalcula el subtotal con el precio histórico guardado.
        detalle.setSubtotal(calcularSubtotal(
                detalle.getPrecioUnitario(), nuevaCantidad));

        // Recalcula el importe total de la venta.
        recalcularImporteTotal(venta);

        ventaRepository.save(venta);

        return detalle;
    }

    // Elimina un detalle de una venta en borrador.
    public void eliminarDetalle(
            Long ventaId,
            Long detalleId,
            Long usuarioAutenticadoId,
            String perfil) {

        Venta venta = obtenerVentaEditable(
                ventaId, usuarioAutenticadoId, perfil);

        DetalleVenta detalle = detalleVentaRepository.findById(detalleId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El detalle de venta no existe."));

        // Comprueba que el detalle pertenezca a la venta indicada.
        if (!Objects.equals(detalle.getVenta().getId(), ventaId)) {
            throw new IllegalArgumentException(
                    "El detalle no pertenece a esta venta.");
        }

        // Elimina el detalle de la colección de la venta.
        venta.eliminarDetalle(detalle);

        // Recalcula el importe total.
        recalcularImporteTotal(venta);

        ventaRepository.save(venta);
    }

    // Obtiene una venta y comprueba que pueda ser modificada por el usuario.
    private Venta obtenerVentaEditable(
            Long ventaId,
            Long usuarioAutenticadoId,
            String perfil) {

        Venta venta = consultarVenta(ventaId);

        // Solo se pueden modificar ventas en estado BORRADOR.
        if (venta.getEstado() != EstadoVenta.BORRADOR) {
            throw new IllegalStateException(
                    "Solo se pueden modificar ventas en estado BORRADOR.");
        }

        boolean esJefe = "Jefe".equalsIgnoreCase(perfil);
        boolean esEncargado = "Encargado".equalsIgnoreCase(perfil);
        boolean esRecepcionista = "Recepcionista".equalsIgnoreCase(perfil);

        if (!esJefe && !esEncargado && !esRecepcionista) {
            throw new SecurityException(
                    "El perfil no tiene permisos para modificar ventas.");
        }

        // El Recepcionista solo puede modificar sus propias ventas.
        if (esRecepcionista
                && !Objects.equals(
                        venta.getUsuario().getId(), usuarioAutenticadoId)) {
            throw new SecurityException(
                    "El Recepcionista solo puede modificar sus propias ventas.");
        }

        return venta;
    }

    // Comprueba que la cantidad sea un entero positivo.
    private void validarCantidad(Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser un número entero positivo.");
        }
    }

    // Calcula el subtotal de un detalle.
    private BigDecimal calcularSubtotal(
            BigDecimal precioUnitario,
            Integer cantidad) {

        return precioUnitario
                .multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // Recalcula el importe total sumando todos los detalles de la venta.
    private void recalcularImporteTotal(Venta venta) {

        BigDecimal importeTotal = BigDecimal.ZERO;

        for (DetalleVenta detalle : venta.getDetalles()) {
            importeTotal = importeTotal.add(detalle.getSubtotal());
        }

        venta.setImporteTotal(
                importeTotal.setScale(2, RoundingMode.HALF_UP));
    }

    // Elimina un borrador según los permisos del perfil autenticado.
    public void eliminarBorrador(
            Long ventaId,
            Long usuarioAutenticadoId,
            String perfil) {

        Venta venta = consultarVenta(ventaId);

        // Impide eliminar ventas completadas.
        if (venta.getEstado() != EstadoVenta.BORRADOR) {
            throw new IllegalStateException(
                    "Solo se pueden eliminar ventas en estado BORRADOR.");
        }

        boolean esJefe = "Jefe".equalsIgnoreCase(perfil);
        boolean esEncargado = "Encargado".equalsIgnoreCase(perfil);
        boolean esRecepcionista = "Recepcionista".equalsIgnoreCase(perfil);

        if (!esJefe && !esEncargado && !esRecepcionista) {
            throw new SecurityException(
                    "El perfil no tiene permisos para eliminar ventas.");
        }

        // El Recepcionista solo puede eliminar sus propios borradores.
        if (esRecepcionista
                && !Objects.equals(
                        venta.getUsuario().getId(), usuarioAutenticadoId)) {
            throw new SecurityException(
                    "El Recepcionista solo puede eliminar sus propias ventas.");
        }

        // El Jefe y el Encargado pueden eliminar cualquier borrador.
        ventaRepository.delete(venta);
    }
}