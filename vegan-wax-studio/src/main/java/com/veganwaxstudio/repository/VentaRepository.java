package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.Venta;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

// Repositorio para gestionar las operaciones de persistencia de las ventas.
public interface VentaRepository extends JpaRepository<Venta, Long> {

	// Consulta todas las ventas cargando también los datos del usuario.
	@Query("SELECT v FROM Venta v JOIN FETCH v.usuario")
	List<Venta> findAllConUsuario();

	// Consulta una venta por su identificador y carga también el usuario.
	@Query("SELECT v FROM Venta v JOIN FETCH v.usuario WHERE v.id = :id")
	Optional<Venta> findByIdConUsuario(@Param("id") Long id);

	// Consulta las ventas registradas por un usuario.
	@Query("SELECT v FROM Venta v JOIN FETCH v.usuario WHERE v.usuario.id = :usuarioId")
	List<Venta> findByUsuarioId(@Param("usuarioId") Long usuarioId);

	// Consulta las ventas según su estado.
	@Query("SELECT v FROM Venta v JOIN FETCH v.usuario WHERE v.estado = :estado")
	List<Venta> findByEstado(@Param("estado") EstadoVenta estado);

	// Consulta las ventas de un usuario según su estado.
	@Query("SELECT v FROM Venta v JOIN FETCH v.usuario WHERE v.usuario.id = :usuarioId AND v.estado = :estado")
	List<Venta> findByUsuarioIdAndEstado(
			@Param("usuarioId") Long usuarioId,
			@Param("estado") EstadoVenta estado
	);

	// Busca y bloquea una venta mientras se realiza su confirmación.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT v FROM Venta v JOIN FETCH v.usuario WHERE v.id = :id")
	Optional<Venta> findByIdForUpdate(@Param("id") Long id);
}