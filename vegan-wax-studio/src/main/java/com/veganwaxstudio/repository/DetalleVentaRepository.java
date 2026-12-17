package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.DetalleVenta;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Repositorio para gestionar los detalles de las ventas.
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Consulta los detalles de una venta incluyendo sus productos y servicios asociados.
    @EntityGraph(attributePaths = {"producto", "servicioDepilacion"})
    List<DetalleVenta> findByVentaId(Long ventaId);
}
