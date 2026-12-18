package com.veganwaxstudio.repository;

import com.veganwaxstudio.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Repositorio encargado de realizar las operaciones de acceso a datos de los productos.
public interface ProductoRepository extends JpaRepository<Producto, Long> {

	// Comprueba si ya existe un producto con el mismo código de referencia.
	boolean existsByCodigoReferenciaIgnoreCase(String codigoReferencia);

	// Busca un producto mediante su código de referencia, sin distinguir mayúsculas y minúsculas.
	Optional<Producto> findByCodigoReferenciaIgnoreCase(String codigoReferencia);

	// Comprueba si existe otro producto con el mismo código de referencia y distinto identificador.
	boolean existsByCodigoReferenciaIgnoreCaseAndIdNot(String codigoReferencia, Long id);

	// Comprueba si una categoría tiene productos activos asociados.
	boolean existsByCategoriaIdAndActivoTrue(Long categoriaId);

	// Consulta todos los productos activos.
	List<Producto> findByActivoTrue();

	// Busca un producto y bloquea su registro mientras dure la transacción.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Producto p WHERE p.id = :id")
	Optional<Producto> findByIdForUpdate(@Param("id") Long id);
}