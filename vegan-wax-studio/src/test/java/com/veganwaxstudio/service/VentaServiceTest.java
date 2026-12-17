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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Pruebas automáticas de la lógica de negocio de las ventas.
@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private DetalleVentaRepository detalleVentaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ServicioDepilacionRepository servicioDepilacionRepository;

    @InjectMocks
    private VentaService ventaService;

    private Usuario usuario;
    private Venta venta;
    private Producto producto;
    private ServicioDepilacion servicio;

    // Prepara los datos necesarios para las pruebas.
    @BeforeEach
    void prepararDatos() {

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombreUsuario("recepcionista");
        usuario.setActivo(true);

        venta = crearVenta(EstadoVenta.BORRADOR);

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Cera vegana");
        producto.setPrecioVenta(new BigDecimal("12.50"));
        producto.setCantidadDisponible(20);
        producto.setActivo(true);

        servicio = new ServicioDepilacion();
        servicio.setId(1L);
        servicio.setNombre("Piernas completas");
        servicio.setPrecio(new BigDecimal("25.00"));
        servicio.setActivo(true);
    }

    // Comprueba que se registra correctamente una venta en borrador.
    @Test
    void registrarVentaCorrectamente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Venta resultado = ventaService.registrarVenta(1L);

        assertNotNull(resultado);
        assertSame(usuario, resultado.getUsuario());
        assertEquals(EstadoVenta.BORRADOR, resultado.getEstado());
        assertEquals(BigDecimal.ZERO, resultado.getImporteTotal());

        verify(ventaRepository).save(any(Venta.class));
    }

    // Comprueba que no se registra una venta con un usuario inexistente.
    @Test
    void rechazarVentaConUsuarioInexistente() {

        when(usuarioRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(99L));

        verify(ventaRepository, never()).save(any(Venta.class));
    }

    // Comprueba que no se registra una venta con un usuario inactivo.
    @Test
    void rechazarVentaConUsuarioInactivo() {

        usuario.setActivo(false);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.registrarVenta(1L));

        verify(ventaRepository, never()).save(any(Venta.class));
    }

    // Comprueba que se añade correctamente un producto a una venta.
    @Test
    void agregarProductoCorrectamente() {

        prepararVentaEditable();

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(producto));

        when(ventaRepository.saveAndFlush(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        DetalleVenta resultado = ventaService.agregarProducto(
                1L, 1L, 2, 1L, "Recepcionista");

        assertNotNull(resultado);
        assertSame(producto, resultado.getProducto());
        assertSame(venta, resultado.getVenta());
        assertEquals(2, resultado.getCantidad());
        assertEquals(new BigDecimal("12.50"), resultado.getPrecioUnitario());
        assertEquals(new BigDecimal("25.00"), resultado.getSubtotal());
        assertEquals(new BigDecimal("25.00"), venta.getImporteTotal());

        verify(ventaRepository).saveAndFlush(venta);
    }

    // Comprueba que se añade correctamente un servicio a una venta.
    @Test
    void agregarServicioCorrectamente() {

        prepararVentaEditable();

        when(servicioDepilacionRepository.findById(1L))
                .thenReturn(Optional.of(servicio));

        when(ventaRepository.saveAndFlush(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        DetalleVenta resultado = ventaService.agregarServicio(
                1L, 1L, 2, 1L, "Recepcionista");

        assertNotNull(resultado);
        assertSame(servicio, resultado.getServicioDepilacion());
        assertSame(venta, resultado.getVenta());
        assertEquals(2, resultado.getCantidad());
        assertEquals(new BigDecimal("25.00"), resultado.getPrecioUnitario());
        assertEquals(new BigDecimal("50.00"), resultado.getSubtotal());
        assertEquals(new BigDecimal("50.00"), venta.getImporteTotal());

        verify(ventaRepository).saveAndFlush(venta);
    }

    // Comprueba que se pueden combinar productos y servicios en una venta.
    @Test
    void combinarProductosYServiciosEnUnaVenta() {

        prepararVentaEditable();

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(producto));

        when(servicioDepilacionRepository.findById(1L))
                .thenReturn(Optional.of(servicio));

        when(ventaRepository.saveAndFlush(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ventaService.agregarProducto(1L, 1L, 2, 1L, "Encargado");
        ventaService.agregarServicio(1L, 1L, 1, 1L, "Encargado");

        assertEquals(2, venta.getDetalles().size());

        // 2 productos de 12,50 € y 1 servicio de 25,00 €.
        assertEquals(new BigDecimal("50.00"), venta.getImporteTotal());

        verify(ventaRepository, times(2)).saveAndFlush(venta);
    }

    // Comprueba que se rechaza una cantidad nula o no positiva.
    @Test
    void rechazarCantidadInvalida() {

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, 0, 1L, "Jefe"));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, -1, 1L, "Jefe"));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, null, 1L, "Jefe"));

        verifyNoInteractions(ventaRepository, productoRepository);
    }

    // Comprueba que no se añade un producto inexistente.
    @Test
    void rechazarProductoInexistente() {

        prepararVentaEditable();

        when(productoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.agregarProducto(
                        1L, 99L, 1, 1L, "Jefe"));

        verify(ventaRepository, never()).saveAndFlush(any(Venta.class));
    }

    // Comprueba que no se añade un producto inactivo.
    @Test
    void rechazarProductoInactivo() {

        prepararVentaEditable();
        producto.setActivo(false);

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(producto));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, 1, 1L, "Jefe"));

        verify(ventaRepository, never()).saveAndFlush(any(Venta.class));
    }

    // Comprueba que no se añade un servicio inactivo.
    @Test
    void rechazarServicioInactivo() {

        prepararVentaEditable();
        servicio.setActivo(false);

        when(servicioDepilacionRepository.findById(1L))
                .thenReturn(Optional.of(servicio));

        assertThrows(IllegalArgumentException.class,
                () -> ventaService.agregarServicio(
                        1L, 1L, 1, 1L, "Jefe"));

        verify(ventaRepository, never()).saveAndFlush(any(Venta.class));
    }

    // Comprueba que se modifica la cantidad de un detalle.
    @Test
    void modificarCantidadDetalleCorrectamente() {

        prepararVentaEditable();

        DetalleVenta detalle = crearDetalleProducto(2);
        venta.agregarDetalle(detalle);

        when(detalleVentaRepository.findById(1L))
                .thenReturn(Optional.of(detalle));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        DetalleVenta resultado = ventaService.modificarCantidadDetalle(
                1L, 1L, 3, 1L, "Recepcionista");

        assertSame(detalle, resultado);
        assertEquals(3, resultado.getCantidad());
        assertEquals(new BigDecimal("37.50"), resultado.getSubtotal());
        assertEquals(new BigDecimal("37.50"), venta.getImporteTotal());

        verify(ventaRepository).save(venta);
    }

    // Comprueba que se elimina un detalle y se recalcula el importe.
    @Test
    void eliminarDetalleCorrectamente() {

        prepararVentaEditable();

        DetalleVenta detalle = crearDetalleProducto(2);
        venta.agregarDetalle(detalle);
        venta.setImporteTotal(new BigDecimal("25.00"));

        when(detalleVentaRepository.findById(1L))
                .thenReturn(Optional.of(detalle));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ventaService.eliminarDetalle(1L, 1L, 1L, "Recepcionista");

        assertTrue(venta.getDetalles().isEmpty());
        assertNull(detalle.getVenta());
        assertEquals(new BigDecimal("0.00"), venta.getImporteTotal());

        verify(ventaRepository).save(venta);
    }

    // Comprueba que un Recepcionista no modifica ventas de otros usuarios.
    @Test
    void rechazarModificacionDeVentaAjenaPorRecepcionista() {

        prepararVentaEditable();

        assertThrows(SecurityException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, 1, 2L, "Recepcionista"));

        verifyNoInteractions(productoRepository);
        verify(ventaRepository, never()).saveAndFlush(any(Venta.class));
    }

    // Comprueba que un Encargado puede modificar ventas de otros usuarios.
    @Test
    void permitirModificacionDeVentaAjenaPorEncargado() {

        prepararVentaEditable();

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(producto));

        when(ventaRepository.saveAndFlush(any(Venta.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        DetalleVenta resultado = ventaService.agregarProducto(
                1L, 1L, 1, 2L, "Encargado");

        assertNotNull(resultado);
        assertEquals(new BigDecimal("12.50"), venta.getImporteTotal());

        verify(ventaRepository).saveAndFlush(venta);
    }

    // Comprueba que no se modifica una venta completada.
    @Test
    void rechazarModificacionDeVentaCompletada() {

        venta = crearVenta(EstadoVenta.COMPLETADA);

        when(ventaRepository.findByIdConUsuario(1L))
                .thenReturn(Optional.of(venta));

        assertThrows(IllegalStateException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, 1, 1L, "Jefe"));

        verifyNoInteractions(productoRepository);
        verify(ventaRepository, never()).saveAndFlush(any(Venta.class));
    }

    // Comprueba que un perfil sin permisos no puede modificar una venta.
    @Test
    void rechazarModificacionPorPerfilSinPermisos() {

        prepararVentaEditable();

        assertThrows(SecurityException.class,
                () -> ventaService.agregarProducto(
                        1L, 1L, 1, 1L, "Perfil desconocido"));

        verifyNoInteractions(productoRepository);
        verify(ventaRepository, never()).saveAndFlush(any(Venta.class));
    }

    // Prepara una venta editable y configura su consulta en el repositorio.
    private void prepararVentaEditable() {

        when(ventaRepository.findByIdConUsuario(1L))
                .thenReturn(Optional.of(venta));
    }

    // Construye una venta con usuario y estado determinados.
    private Venta crearVenta(EstadoVenta estado) {

        Venta nueva = new Venta();
        nueva.setUsuario(usuario);
        nueva.setEstado(estado);

        asignarId(nueva, 1L);

        return nueva;
    }

    // Construye un detalle de producto con una cantidad determinada.
    private DetalleVenta crearDetalleProducto(Integer cantidad) {

        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(producto.getPrecioVenta());
        detalle.setSubtotal(
                producto.getPrecioVenta().multiply(BigDecimal.valueOf(cantidad)));

        asignarId(detalle, 1L);

        return detalle;
    }

    // Asigna identificadores a las entidades para las pruebas unitarias.
    private void asignarId(Object entidad, Long id) {

        try {
            Field campo = entidad.getClass().getDeclaredField("id");
            campo.setAccessible(true);
            campo.set(entidad, id);

        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "No se pudo asignar el identificador de prueba.", e);
        }
    }
}