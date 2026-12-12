package com.veganwaxstudio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.veganwaxstudio.service.ServicioDepilacionService;

// Controlador web encargado de mostrar la gestión de servicios de depilación.
@Controller
@RequestMapping("/servicios-depilacion")
public class ServicioDepilacionWebController {

    // Servicio que permite consultar los servicios registrados.
    private final ServicioDepilacionService servicioService;

    // Constructor para inyectar el servicio de gestión de servicios.
    public ServicioDepilacionWebController(
            ServicioDepilacionService servicioService) {
        this.servicioService = servicioService;
    }

    // Muestra la pantalla con todos los servicios registrados.
    @GetMapping
    public String mostrarServicios(Model model) {

        // Recupera los servicios activos e inactivos.
        model.addAttribute(
                "servicios",
                servicioService.consultarTodos()
        );

        // Devuelve la plantilla de gestión de servicios de depilación.
        return "servicios-depilacion";
    }
}