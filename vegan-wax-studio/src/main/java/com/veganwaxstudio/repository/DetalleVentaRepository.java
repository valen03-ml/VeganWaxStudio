package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// Repositorio para gestionar los detalles de las ventas.
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    // Consulta todos los detalles asociados a una venta.
    List<DetalleVenta> findByVentaId(Long ventaId);
}
