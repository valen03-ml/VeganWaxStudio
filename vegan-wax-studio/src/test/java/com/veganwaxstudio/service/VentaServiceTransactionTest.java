package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.DetalleVenta;
import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.Producto;
import com.veganwaxstudio.entity.Usuario;
import com.veganwaxstudio.entity.Venta;

import com.veganwaxstudio.repository.ProductoRepository;
import com.veganwaxstudio.repository.UsuarioRepository;
import com.veganwaxstudio.repository.VentaRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

// Pruebas de integración para comprobar las transacciones y el rollback de las ventas.
@SpringBootTest
class VentaServiceTransactionTest {

	@Autowired
	private VentaService ventaService;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@MockitoSpyBean
	private ProductoRepository productoRepository;

	@MockitoSpyBean
	private VentaRepository ventaRepository;

	private Long ventaPruebaId;

	// Elimina la venta temporal creada durante cada prueba.
	@AfterEach
	void limpiarDatos() {

		if (ventaPruebaId != null) {
			ventaRepository.deleteById(ventaPruebaId);
			ventaPruebaId = null;
		}
	}

	// Comprueba que un fallo al guardar la venta revierte el descuento del stock.
	@Test
	void rollbackSiFallaElGuardadoDeLaVenta() {

		Venta venta = crearVentaDePrueba();

		Long productoId = venta.getDetalles().get(0).getProducto().getId();
		Long usuarioId = venta.getUsuario().getId();

		Integer stockInicial = productoRepository.findById(productoId)
				.orElseThrow()
				.getCantidadDisponible();

		// Simula un error al guardar la venta, después de actualizar el stock.
		doThrow(new IllegalStateException("Fallo simulado al guardar la venta"))
				.when(ventaRepository)
				.saveAndFlush(any(Venta.class));

		assertThrows(IllegalStateException.class,
				() -> ventaService.confirmarVenta(
						ventaPruebaId, usuarioId, "Jefe"));

		// Comprueba que MySQL ha recuperado el stock original.
		Producto productoRecuperado = productoRepository.findById(productoId)
				.orElseThrow();

		assertEquals(stockInicial, productoRecuperado.getCantidadDisponible());

		// Comprueba que la venta continúa en borrador.
		Venta ventaRecuperada = ventaRepository.findById(ventaPruebaId)
				.orElseThrow();

		assertEquals(EstadoVenta.BORRADOR, ventaRecuperada.getEstado());
	}

	// Comprueba que un fallo al actualizar el stock revierte toda la operación.
	@Test
	void rollbackSiFallaLaActualizacionDelStock() {

		Venta venta = crearVentaDePrueba();

		Long productoId = venta.getDetalles().get(0).getProducto().getId();
		Long usuarioId = venta.getUsuario().getId();

		Integer stockInicial = productoRepository.findById(productoId)
				.orElseThrow()
				.getCantidadDisponible();

		// Simula un fallo al ejecutar el flush de los productos.
		doThrow(new IllegalStateException("Fallo simulado al actualizar el stock"))
				.when(productoRepository)
				.flush();

		assertThrows(IllegalStateException.class,
				() -> ventaService.confirmarVenta(
						ventaPruebaId, usuarioId, "Jefe"));

		// Comprueba que las existencias conservan su valor original.
		Producto productoRecuperado = productoRepository.findById(productoId)
				.orElseThrow();

		assertEquals(stockInicial, productoRecuperado.getCantidadDisponible());

		// Comprueba que la venta no se ha completado.
		Venta ventaRecuperada = ventaRepository.findById(ventaPruebaId)
				.orElseThrow();

		assertEquals(EstadoVenta.BORRADOR, ventaRecuperada.getEstado());
	}

	// Crea una venta temporal utilizando un usuario y un producto existentes.
	private Venta crearVentaDePrueba() {

		// Busca un usuario activo de la base de datos.
		Usuario usuario = usuarioRepository.findAll()
				.stream()
				.filter(u -> Boolean.TRUE.equals(u.getActivo()))
				.findFirst()
				.orElseThrow(() -> new IllegalStateException(
						"No hay usuarios activos para realizar la prueba."));

		// Busca un producto activo que tenga existencias disponibles.
		Producto producto = productoRepository.findByActivoTrue()
				.stream()
				.filter(p -> p.getCantidadDisponible() != null
						&& p.getCantidadDisponible() > 0)
				.min(Comparator.comparing(Producto::getId))
				.orElseThrow(() -> new IllegalStateException(
						"No hay productos activos con existencias."));

		// Crea una venta temporal en estado borrador.
		Venta venta = new Venta();
		venta.setUsuario(usuario);
		venta.setEstado(EstadoVenta.BORRADOR);

		// Añade una unidad del producto a la venta.
		DetalleVenta detalle = new DetalleVenta();
		detalle.setProducto(producto);
		detalle.setCantidad(1);
		detalle.setPrecioUnitario(producto.getPrecioVenta());
		detalle.setSubtotal(producto.getPrecioVenta());

		venta.agregarDetalle(detalle);
		venta.setImporteTotal(detalle.getSubtotal());

		// Guarda la venta y su detalle en MySQL.
		Venta ventaGuardada = ventaRepository.saveAndFlush(venta);

		ventaPruebaId = ventaGuardada.getId();

		return ventaGuardada;
	}
}