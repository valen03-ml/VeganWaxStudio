package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.CategoriaProducto;
import com.veganwaxstudio.entity.Producto;
import com.veganwaxstudio.repository.CategoriaProductoRepository;
import com.veganwaxstudio.repository.ProductoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

// Servicio que contiene la lógica de negocio para gestionar productos.
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaProductoRepository categoriaProductoRepository;

    // Constructor para inyectar los repositorios necesarios.
    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaProductoRepository categoriaProductoRepository) {

        this.productoRepository = productoRepository;
        this.categoriaProductoRepository = categoriaProductoRepository;
    }

    // Registra un producto y genera automáticamente su código de referencia.
    @Transactional
    public Producto registrar(Producto producto) {

        // Comprueba que la categoría indicada exista.
        Long categoriaId = producto.getCategoria().getId();

        CategoriaProducto categoria = categoriaProductoRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La categoría indicada no existe"));

        // Impide asignar productos a categorías que estén desactivadas.
        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new IllegalArgumentException(
                    "No se pueden registrar productos en una categoría inactiva");
        }

        // Asocia al producto la categoría recuperada de la base de datos.
        producto.setCategoria(categoria);

        // Establece el producto como activo al registrarlo.
        producto.setActivo(true);

        // Asigna temporalmente un código único para poder guardar el producto
        // y obtener el identificador autogenerado por la base de datos.
        producto.setCodigoReferencia("TEMP-" + UUID.randomUUID());

        // Guarda el producto y fuerza la escritura para obtener su identificador.
        Producto productoGuardado = productoRepository.saveAndFlush(producto);

        // Utiliza el identificador para proponer el código definitivo.
        long numeroCodigo = productoGuardado.getId();
        String codigoGenerado;

        // Comprueba que el código generado no esté ya utilizado.
        do {
            codigoGenerado = String.format("PROD-%04d", numeroCodigo);
            numeroCodigo++;
        } while (productoRepository.existsByCodigoReferenciaIgnoreCase(codigoGenerado));

        // Asigna el código definitivo generado por el sistema.
        productoGuardado.setCodigoReferencia(codigoGenerado);

        // Guarda el producto con su código definitivo.
        return productoRepository.save(productoGuardado);
    }

    // Consulta todos los productos registrados, activos e inactivos.
    @Transactional(readOnly = true)
    public List<Producto> consultarTodos() {
        return productoRepository.findAll();
    }

    // Consulta únicamente los productos que están activos.
    @Transactional(readOnly = true)
    public List<Producto> consultarActivos() {
        return productoRepository.findAll()
                .stream()
                .filter(producto -> Boolean.TRUE.equals(producto.getActivo()))
                .toList();
    }

    // Modifica los datos de un producto existente.
    @Transactional
    public Producto modificar(Long id, Producto datosActualizados) {

        // Busca el producto que se desea modificar.
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto indicado no existe"));

        // Busca la categoría indicada.
        Long categoriaId = datosActualizados.getCategoria().getId();

        CategoriaProducto categoria = categoriaProductoRepository.findById(categoriaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La categoría indicada no existe"));

        // Impide asignar productos a categorías que estén desactivadas.
        if (!Boolean.TRUE.equals(categoria.getActivo())) {
            throw new IllegalArgumentException(
                    "No se pueden asignar productos a una categoría inactiva");
        }

        // Actualiza los datos del producto.
        // El código de referencia se conserva y no puede modificarse.
        // Tampoco se modifican las existencias ni el estado.
        producto.setNombre(datosActualizados.getNombre());
        producto.setDescripcion(datosActualizados.getDescripcion());
        producto.setMarca(datosActualizados.getMarca());
        producto.setPrecioVenta(datosActualizados.getPrecioVenta());
        producto.setCategoria(categoria);

        // Guarda los cambios en la base de datos.
        return productoRepository.save(producto);
    }

    // Desactiva un producto únicamente cuando no tiene existencias.
    @Transactional
    public Producto desactivar(Long id) {

        // Busca el producto que se desea desactivar.
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto indicado no existe"));

        // Comprueba que el producto esté activo.
        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new IllegalArgumentException(
                    "El producto ya está desactivado");
        }

        // Impide desactivar el producto si todavía tiene existencias.
        // Solo se permite desactivarlo cuando la cantidad disponible es cero.
        if (!Integer.valueOf(0).equals(producto.getCantidadDisponible())) {
            throw new IllegalArgumentException(
                    "No se puede desactivar un producto que todavía tiene existencias");
        }

        // Cambia su estado a inactivo y conserva toda su información.
        producto.setActivo(false);

        // Guarda el cambio en la base de datos.
        return productoRepository.save(producto);
    }

    // Reactiva un producto que estaba desactivado.
    @Transactional
    public Producto reactivar(Long id) {

        // Busca el producto que se desea reactivar.
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El producto indicado no existe"));

        // Comprueba que el producto esté desactivado.
        if (Boolean.TRUE.equals(producto.getActivo())) {
            throw new IllegalArgumentException(
                    "El producto ya está activo");
        }

        // Cambia su estado a activo.
        producto.setActivo(true);

        // Guarda el cambio en la base de datos.
        return productoRepository.save(producto);
    }
}