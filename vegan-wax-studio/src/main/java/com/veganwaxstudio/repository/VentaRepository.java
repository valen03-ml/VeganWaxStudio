package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

//Repositorio para gestionar las operaciones de persistencia de las ventas.
public interface VentaRepository extends JpaRepository<Venta, Long> {

    //Consulta las ventas registradas por un usuario.
    List<Venta> findByUsuarioId(Long usuarioId);

    //Consulta las ventas según su estado.
    List<Venta> findByEstado(EstadoVenta estado);

    //Consulta las ventas de un usuario según su estado.
    List<Venta> findByUsuarioIdAndEstado(Long usuarioId, EstadoVenta estado);
}