package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.Proveedor;
import com.veganwaxstudio.repository.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Servicio encargado de consultar y validar los proveedores de materiales.
@Service
@Transactional
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    // Constructor para inyectar el repositorio de proveedores.
    public ProveedorService(ProveedorRepository proveedorRepository) {
        this.proveedorRepository = proveedorRepository;
    }

    // Consulta todos los proveedores registrados.
    @Transactional(readOnly = true)
    public List<Proveedor> consultarTodos() {
        return proveedorRepository.findAll();
    }

    // Busca un proveedor por su identificador y comprueba que exista y esté activo.
    @Transactional(readOnly = true)
    public Proveedor buscarProveedorActivo(Long id) {

        Proveedor proveedor = proveedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El proveedor indicado no existe"));

        if (!Boolean.TRUE.equals(proveedor.getActivo())) {
            throw new IllegalArgumentException(
                    "No se pueden utilizar proveedores inactivos");
        }

        return proveedor;
    }
}