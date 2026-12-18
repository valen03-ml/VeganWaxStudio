package com.veganwaxstudio.service;

import com.veganwaxstudio.entity.Genero;
import com.veganwaxstudio.entity.ServicioDepilacion;
import com.veganwaxstudio.repository.ServicioDepilacionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Pruebas automáticas del servicio encargado de gestionar los servicios de depilación.
@ExtendWith(MockitoExtension.class)
class ServicioDepilacionServiceTest {

    @Mock
    private ServicioDepilacionRepository servicioRepository;

    @InjectMocks
    private ServicioDepilacionService servicioService;

    private ServicioDepilacion servicio;

    // Prepara un servicio de depilación con datos válidos para las pruebas.
    @BeforeEach
    void prepararDatos() {
        servicio = crearServicio();
    }

    // Comprueba que se registra correctamente un servicio de depilación.
    @Test
    void registrarServicioCorrectamente() {

        when(servicioRepository.existsByNombreIgnoreCaseAndGenero(
                "Piernas completas", Genero.MUJER)).thenReturn(false);

        when(servicioRepository.save(any(ServicioDepilacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ServicioDepilacion resultado = servicioService.registrar(servicio);

        assertNotNull(resultado);
        assertEquals("Piernas completas", resultado.getNombre());
        assertEquals(Genero.MUJER, resultado.getGenero());
        assertEquals(new BigDecimal("25.00"), resultado.getPrecio());
        assertEquals(45, resultado.getDuracionMinutos());
        assertTrue(resultado.getActivo());

        verify(servicioRepository).save(servicio);
    }

    // Comprueba que no se registra un servicio con el mismo nombre y género.
    @Test
    void rechazarServicioDuplicado() {

        when(servicioRepository.existsByNombreIgnoreCaseAndGenero(
                "Piernas completas", Genero.MUJER)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> servicioService.registrar(servicio));

        verify(servicioRepository, never()).save(any(ServicioDepilacion.class));
    }

    // Comprueba que se permite registrar el mismo servicio para otro género.
    @Test
    void permitirMismoServicioParaAmbosGeneros() {

        when(servicioRepository.existsByNombreIgnoreCaseAndGenero(
                "Piernas completas", Genero.HOMBRE)).thenReturn(false);

        servicio.setGenero(Genero.HOMBRE);
        servicio.setPrecio(new BigDecimal("35.00"));
        servicio.setDuracionMinutos(60);

        when(servicioRepository.save(any(ServicioDepilacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ServicioDepilacion resultado = servicioService.registrar(servicio);

        assertEquals(Genero.HOMBRE, resultado.getGenero());
        assertEquals(new BigDecimal("35.00"), resultado.getPrecio());
        assertEquals(60, resultado.getDuracionMinutos());

        verify(servicioRepository).save(servicio);
    }

    // Comprueba que se consultan todos los servicios registrados.
    @Test
    void consultarTodosLosServicios() {

        when(servicioRepository.findAll()).thenReturn(List.of(servicio));

        List<ServicioDepilacion> resultado = servicioService.consultarTodos();

        assertEquals(1, resultado.size());
        assertSame(servicio, resultado.get(0));

        verify(servicioRepository).findAll();
    }

    // Comprueba que se consultan únicamente los servicios activos.
    @Test
    void consultarSoloServiciosActivos() {

        ServicioDepilacion servicioInactivo = crearServicio();
        servicioInactivo.setActivo(false);

        when(servicioRepository.findAll())
                .thenReturn(List.of(servicio, servicioInactivo));

        List<ServicioDepilacion> resultado = servicioService.consultarActivos();

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getActivo());

        verify(servicioRepository).findAll();
    }

    // Comprueba que se modifica correctamente un servicio existente.
    @Test
    void modificarServicioCorrectamente() {

        servicio.setId(1L);
        servicio.setActivo(true);

        ServicioDepilacion datosActualizados = crearServicio();
        datosActualizados.setNombre("Piernas completas");
        datosActualizados.setDescripcion("Depilación completa de piernas");
        datosActualizados.setGenero(Genero.MUJER);
        datosActualizados.setPrecio(new BigDecimal("28.00"));
        datosActualizados.setDuracionMinutos(50);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(servicioRepository.findByNombreIgnoreCaseAndGenero(
                "Piernas completas", Genero.MUJER)).thenReturn(Optional.of(servicio));

        when(servicioRepository.save(any(ServicioDepilacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ServicioDepilacion resultado =
                servicioService.modificar(1L, datosActualizados);

        assertEquals("Piernas completas", resultado.getNombre());
        assertEquals("Depilación completa de piernas", resultado.getDescripcion());
        assertEquals(new BigDecimal("28.00"), resultado.getPrecio());
        assertEquals(50, resultado.getDuracionMinutos());
        assertTrue(resultado.getActivo());

        verify(servicioRepository).save(servicio);
    }

    // Comprueba que no se modifica un servicio que no existe.
    @Test
    void rechazarModificacionServicioInexistente() {

        when(servicioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> servicioService.modificar(99L, crearServicio()));

        verify(servicioRepository, never()).save(any(ServicioDepilacion.class));
    }

    // Comprueba que no se modifica un servicio utilizando un nombre y género duplicados.
    @Test
    void rechazarModificacionConNombreYGeneroDuplicados() {

        servicio.setId(1L);

        ServicioDepilacion otroServicio = crearServicio();
        otroServicio.setId(2L);

        ServicioDepilacion datosActualizados = crearServicio();

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(servicioRepository.findByNombreIgnoreCaseAndGenero(
                "Piernas completas", Genero.MUJER))
                .thenReturn(Optional.of(otroServicio));

        assertThrows(IllegalArgumentException.class,
                () -> servicioService.modificar(1L, datosActualizados));

        verify(servicioRepository, never()).save(any(ServicioDepilacion.class));
    }

    // Comprueba que se desactiva correctamente un servicio.
    @Test
    void desactivarServicioCorrectamente() {

        servicio.setId(1L);
        servicio.setActivo(true);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(servicioRepository.save(any(ServicioDepilacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ServicioDepilacion resultado = servicioService.desactivar(1L);

        assertFalse(resultado.getActivo());

        verify(servicioRepository).save(servicio);
    }

    // Comprueba que no se desactiva un servicio que ya está inactivo.
    @Test
    void rechazarDesactivacionServicioYaInactivo() {

        servicio.setActivo(false);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));

        assertThrows(IllegalArgumentException.class,
                () -> servicioService.desactivar(1L));

        verify(servicioRepository, never()).save(any(ServicioDepilacion.class));
    }

    // Comprueba que se reactiva correctamente un servicio.
    @Test
    void reactivarServicioCorrectamente() {

        servicio.setId(1L);
        servicio.setActivo(false);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));
        when(servicioRepository.save(any(ServicioDepilacion.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ServicioDepilacion resultado = servicioService.reactivar(1L);

        assertTrue(resultado.getActivo());

        verify(servicioRepository).save(servicio);
    }

    // Comprueba que no se reactiva un servicio que ya está activo.
    @Test
    void rechazarReactivacionServicioYaActivo() {

        servicio.setActivo(true);

        when(servicioRepository.findById(1L)).thenReturn(Optional.of(servicio));

        assertThrows(IllegalArgumentException.class,
                () -> servicioService.reactivar(1L));

        verify(servicioRepository, never()).save(any(ServicioDepilacion.class));
    }

    // Construye un servicio de depilación con datos válidos para las pruebas.
    private ServicioDepilacion crearServicio() {

        ServicioDepilacion nuevo = new ServicioDepilacion();

        nuevo.setNombre("Piernas completas");
        nuevo.setDescripcion("Depilación completa de piernas");
        nuevo.setGenero(Genero.MUJER);
        nuevo.setPrecio(new BigDecimal("25.00"));
        nuevo.setDuracionMinutos(45);
        nuevo.setActivo(true);

        return nuevo;
    }
}
