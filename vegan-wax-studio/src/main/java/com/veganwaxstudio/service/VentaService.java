package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.EstadoVenta;
import com.veganwaxstudio.entity.Usuario;
import com.veganwaxstudio.entity.Venta;
import com.veganwaxstudio.repository.UsuarioRepository;
import com.veganwaxstudio.repository.VentaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Gestiona la lógica de negocio de las ventas.
@Service
@Transactional
public class VentaService {

    private final VentaRepository ventaRepository;
    private final UsuarioRepository usuarioRepository;

    // Constructor con las dependencias necesarias.
    public VentaService(
            VentaRepository ventaRepository,
            UsuarioRepository usuarioRepository) {
        this.ventaRepository = ventaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // Registra una nueva venta en estado BORRADOR.
    public Venta registrarVenta(Long usuarioId) {

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("El usuario no existe."));

        // Comprueba que el usuario esté activo.
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "No se puede registrar una venta con un usuario inactivo.");
        }

        Venta venta = new Venta();
        venta.setUsuario(usuario);
        venta.setEstado(EstadoVenta.BORRADOR);

        return ventaRepository.save(venta);
    }

    // Consulta una venta por su identificador, incluyendo sus datos de usuario.
    @Transactional(readOnly = true)
    public Venta consultarVenta(Long ventaId) {

        return ventaRepository.findByIdConUsuario(ventaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("La venta no existe."));
    }

    // Consulta todas las ventas registradas, incluyendo sus datos de usuario.
    @Transactional(readOnly = true)
    public List<Venta> consultarTodas() {
        return ventaRepository.findAllConUsuario();
    }

    // Consulta las ventas registradas por un usuario.
    @Transactional(readOnly = true)
    public List<Venta> consultarPorUsuario(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    // Consulta las ventas según su estado.
    @Transactional(readOnly = true)
    public List<Venta> consultarPorEstado(EstadoVenta estado) {
        return ventaRepository.findByEstado(estado);
    }

    // Elimina un borrador según los permisos del perfil autenticado.
    public void eliminarBorrador(
            Long ventaId,
            Long usuarioAutenticadoId,
            String perfil) {

        Venta venta = consultarVenta(ventaId);

        // Impide eliminar ventas completadas.
        if (venta.getEstado() != EstadoVenta.BORRADOR) {
            throw new IllegalStateException(
                    "Solo se pueden eliminar ventas en estado BORRADOR.");
        }

        // Comprueba que el perfil tenga permiso para eliminar borradores.
        boolean esJefe = "Jefe".equalsIgnoreCase(perfil);
        boolean esEncargado = "Encargado".equalsIgnoreCase(perfil);
        boolean esRecepcionista = "Recepcionista".equalsIgnoreCase(perfil);

        if (!esJefe && !esEncargado && !esRecepcionista) {
            throw new SecurityException(
                    "El perfil no tiene permisos para eliminar ventas.");
        }

        // El Recepcionista solo puede eliminar sus propios borradores.
        if (esRecepcionista
                && !venta.getUsuario().getId().equals(usuarioAutenticadoId)) {
            throw new SecurityException(
                    "El Recepcionista solo puede eliminar sus propias ventas.");
        }

        // El Jefe y el Encargado pueden eliminar cualquier borrador.
        ventaRepository.delete(venta);
    }
}