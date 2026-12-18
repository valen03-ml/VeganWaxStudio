package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.DetalleVenta;
import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.MetodoPago;
import com.veganwaxstudio.entity.Producto;
import com.veganwaxstudio.entity.ServicioDepilacion;
import com.veganwaxstudio.entity.Usuario;
import com.veganwaxstudio.entity.Venta;

import com.veganwaxstudio.repository.DetalleVentaRepository;
import com.veganwaxstudio.repository.ProductoRepository;
import com.veganwaxstudio.repository.ServicioDepilacionRepository;
import com.veganwaxstudio.repository.UsuarioRepository;
import com.veganwaxstudio.repository.VentaRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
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

	@Autowired
	private DetalleVentaRepository detalleVentaRepository;

	@Autowired
	private ServicioDepilacionRepository servicioDepilacionRepository;

	@MockitoSpyBean
	private ProductoRepository productoRepository;

	@MockitoSpyBean
	private VentaRepository ventaRepository;

	private Long ventaPruebaId;
	private Long productoPruebaId;
	private Integer stockInicialPrueba;

	// Elimina la venta temporal y restaura el stock si se ha modificado.
	@AfterEach
	void limpiarDatos() {

		if (ventaPruebaId != null) {
			ventaRepository.deleteById(ventaPruebaId);
			ventaPruebaId = null;
		}

		if (productoPruebaId != null && stockInicialPrueba != null) {

			Producto producto = productoRepository.findById(productoPruebaId)
					.orElseThrow();

			producto.setCantidadDisponible(stockInicialPrueba);
			productoRepository.saveAndFlush(producto);

			productoPruebaId = null;
			stockInicialPrueba = null;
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
						ventaPruebaId,
						usuarioId,
						"Jefe",
						MetodoPago.EFECTIVO));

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
						ventaPruebaId,
						usuarioId,
						"Jefe",
						MetodoPago.EFECTIVO));

		// Comprueba que las existencias conservan su valor original.
		Producto productoRecuperado = productoRepository.findById(productoId)
				.orElseThrow();

		assertEquals(stockInicial, productoRecuperado.getCantidadDisponible());

		// Comprueba que la venta no se ha completado.
		Venta ventaRecuperada = ventaRepository.findById(ventaPruebaId)
				.orElseThrow();

		assertEquals(EstadoVenta.BORRADOR, ventaRecuperada.getEstado());
	}

	// Comprueba que la confirmación guarda la venta y descuenta correctamente el stock.
	@Test
	void confirmarVentaActualizaStockYGuardaDatosCorrectamente() {

		Venta venta = crearVentaDePrueba();

		Long productoId = venta.getDetalles().get(0).getProducto().getId();
		Long usuarioId = venta.getUsuario().getId();

		Producto producto = productoRepository.findById(productoId)
				.orElseThrow();

		// Guarda el stock original para restaurarlo al terminar la prueba.
		productoPruebaId = productoId;
		stockInicialPrueba = producto.getCantidadDisponible();

		BigDecimal importeEsperado = venta.getImporteTotal();

		// Confirma la venta utilizando tarjeta como método de pago.
		ventaService.confirmarVenta(
				ventaPruebaId,
				usuarioId,
				"Jefe",
				MetodoPago.TARJETA);

		// Recupera la venta desde la base de datos.
		Venta ventaRecuperada = ventaRepository.findById(ventaPruebaId)
				.orElseThrow();

		assertEquals(EstadoVenta.COMPLETADA, ventaRecuperada.getEstado());
		assertEquals(MetodoPago.TARJETA, ventaRecuperada.getMetodoPago());
		assertEquals(0, importeEsperado.compareTo(ventaRecuperada.getImporteTotal()));

		// Comprueba que el descuento de stock se ha guardado en MySQL.
		Producto productoRecuperado = productoRepository.findById(productoId)
				.orElseThrow();

		assertEquals(
				stockInicialPrueba - 1,
				productoRecuperado.getCantidadDisponible());
	}

	// Comprueba que una venta con servicios no modifica las existencias.
	@Test
	void confirmarVentaSoloConServiciosNoModificaStock() {

		Producto producto = buscarProductoConStock();
		Integer stockInicial = producto.getCantidadDisponible();

		Venta venta = crearVentaSoloConServicio();
		Long usuarioId = venta.getUsuario().getId();

		// Confirma la venta sin productos.
		ventaService.confirmarVenta(
				ventaPruebaId,
				usuarioId,
				"Jefe",
				MetodoPago.EFECTIVO);

		// Comprueba que la venta se ha completado.
		Venta ventaRecuperada = ventaRepository.findById(ventaPruebaId)
				.orElseThrow();

		assertEquals(EstadoVenta.COMPLETADA, ventaRecuperada.getEstado());
		assertEquals(MetodoPago.EFECTIVO, ventaRecuperada.getMetodoPago());

		// Comprueba que las existencias no han cambiado.
		Producto productoRecuperado = productoRepository.findById(producto.getId())
				.orElseThrow();

		assertEquals(stockInicial, productoRecuperado.getCantidadDisponible());
	}

	// Comprueba que una venta combinada solo descuenta las unidades de productos.
	@Test
	void confirmarVentaCombinadaDescuentaSoloProductos() {

		Venta venta = crearVentaCombinada();

		Long productoId = venta.getDetalles()
				.stream()
				.filter(d -> d.getProducto() != null)
				.findFirst()
				.orElseThrow()
				.getProducto()
				.getId();

		Long usuarioId = venta.getUsuario().getId();

		Producto producto = productoRepository.findById(productoId)
				.orElseThrow();

		// Guarda el stock original para restaurarlo al terminar la prueba.
		productoPruebaId = productoId;
		stockInicialPrueba = producto.getCantidadDisponible();

		Integer cantidadVendida = venta.getDetalles()
				.stream()
				.filter(d -> d.getProducto() != null)
				.mapToInt(DetalleVenta::getCantidad)
				.sum();

		// Confirma la venta que contiene un producto y un servicio.
		ventaService.confirmarVenta(
				ventaPruebaId,
				usuarioId,
				"Jefe",
				MetodoPago.TARJETA);

		// Comprueba que la venta se ha completado.
		Venta ventaRecuperada = ventaRepository.findById(ventaPruebaId)
				.orElseThrow();

		assertEquals(EstadoVenta.COMPLETADA, ventaRecuperada.getEstado());
		assertEquals(MetodoPago.TARJETA, ventaRecuperada.getMetodoPago());

		// Comprueba que solo se han descontado las unidades del producto.
		Producto productoRecuperado = productoRepository.findById(productoId)
				.orElseThrow();

		assertEquals(
				stockInicialPrueba - cantidadVendida,
				productoRecuperado.getCantidadDisponible());

		// Recupera los detalles mediante el repositorio para evitar problemas de carga diferida.
		var detallesRecuperados = detalleVentaRepository.findByVentaId(ventaPruebaId);

		// Comprueba que la venta contiene ambos tipos de conceptos.
		assertTrue(detallesRecuperados.stream()
				.anyMatch(d -> d.getProducto() != null));

		assertTrue(detallesRecuperados.stream()
				.anyMatch(d -> d.getServicioDepilacion() != null));
	}

	// Crea una venta temporal utilizando un usuario y un producto existentes.
	private Venta crearVentaDePrueba() {

		Usuario usuario = buscarUsuarioActivo();
		Producto producto = buscarProductoConStock();

		Venta venta = new Venta();
		venta.setUsuario(usuario);
		venta.setEstado(EstadoVenta.BORRADOR);

		DetalleVenta detalle = new DetalleVenta();
		detalle.setProducto(producto);
		detalle.setCantidad(1);
		detalle.setPrecioUnitario(producto.getPrecioVenta());
		detalle.setSubtotal(producto.getPrecioVenta());

		venta.agregarDetalle(detalle);
		venta.setImporteTotal(detalle.getSubtotal());

		return guardarVenta(venta);
	}

	// Crea una venta temporal que contiene exclusivamente un servicio.
	private Venta crearVentaSoloConServicio() {

		Usuario usuario = buscarUsuarioActivo();
		ServicioDepilacion servicio = buscarServicioActivo();

		Venta venta = new Venta();
		venta.setUsuario(usuario);
		venta.setEstado(EstadoVenta.BORRADOR);

		DetalleVenta detalle = crearDetalleServicio(servicio);

		venta.agregarDetalle(detalle);
		venta.setImporteTotal(detalle.getSubtotal());

		return guardarVenta(venta);
	}

	// Crea una venta temporal que contiene un producto y un servicio.
	private Venta crearVentaCombinada() {

		Usuario usuario = buscarUsuarioActivo();
		Producto producto = buscarProductoConStock();
		ServicioDepilacion servicio = buscarServicioActivo();

		Venta venta = new Venta();
		venta.setUsuario(usuario);
		venta.setEstado(EstadoVenta.BORRADOR);

		DetalleVenta detalleProducto = new DetalleVenta();
		detalleProducto.setProducto(producto);
		detalleProducto.setCantidad(1);
		detalleProducto.setPrecioUnitario(producto.getPrecioVenta());
		detalleProducto.setSubtotal(producto.getPrecioVenta());

		DetalleVenta detalleServicio = crearDetalleServicio(servicio);

		venta.agregarDetalle(detalleProducto);
		venta.agregarDetalle(detalleServicio);

		venta.setImporteTotal(
				detalleProducto.getSubtotal().add(detalleServicio.getSubtotal()));

		return guardarVenta(venta);
	}

	// Crea un detalle asociado a un servicio activo.
	private DetalleVenta crearDetalleServicio(ServicioDepilacion servicio) {

		DetalleVenta detalle = new DetalleVenta();
		detalle.setServicioDepilacion(servicio);
		detalle.setCantidad(1);
		detalle.setPrecioUnitario(servicio.getPrecio());
		detalle.setSubtotal(servicio.getPrecio());

		return detalle;
	}

	// Guarda una venta temporal en la base de datos.
	private Venta guardarVenta(Venta venta) {

		Venta ventaGuardada = ventaRepository.saveAndFlush(venta);
		ventaPruebaId = ventaGuardada.getId();

		return ventaGuardada;
	}

	// Busca un usuario activo para las pruebas.
	private Usuario buscarUsuarioActivo() {

		return usuarioRepository.findAll()
				.stream()
				.filter(u -> Boolean.TRUE.equals(u.getActivo()))
				.findFirst()
				.orElseThrow(() -> new IllegalStateException(
						"No hay usuarios activos para realizar la prueba."));
	}

	// Busca un producto activo con existencias disponibles.
	private Producto buscarProductoConStock() {

		return productoRepository.findByActivoTrue()
				.stream()
				.filter(p -> p.getCantidadDisponible() != null
						&& p.getCantidadDisponible() > 0)
				.min(Comparator.comparing(Producto::getId))
				.orElseThrow(() -> new IllegalStateException(
						"No hay productos activos con existencias."));
	}

	// Busca un servicio activo para las pruebas.
	private ServicioDepilacion buscarServicioActivo() {

		return servicioDepilacionRepository.findByActivoTrue()
				.stream()
				.findFirst()
				.orElseThrow(() -> new IllegalStateException(
						"No hay servicios activos para realizar la prueba."));
	}
}