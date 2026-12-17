package com.veganwaxstudio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.veganwaxstudio.service.VentaService;

// Controlador web encargado de mostrar la gestión de ventas.
@Controller
@RequestMapping("/ventas")
public class VentaWebController {

    // Servicio que permite consultar las ventas registradas.
    private final VentaService ventaService;

    // Constructor para inyectar el servicio de gestión de ventas.
    public VentaWebController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    // Muestra la pantalla con todas las ventas registradas.
    @GetMapping
    public String mostrarVentas(Model model) {

        // Recupera todas las ventas registradas.
        model.addAttribute(
                "ventas",
                ventaService.consultarTodas()
        );

        // Devuelve la plantilla de gestión de ventas.
        return "ventas";
    }
}
