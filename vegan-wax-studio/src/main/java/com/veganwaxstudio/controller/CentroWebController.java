package com.veganwaxstudio.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.veganwaxstudio.service.CentroService;

// Controlador web encargado de mostrar y preparar los datos de la pantalla del centro.
@Controller
@RequestMapping("/centro")
public class CentroWebController {

    private final CentroService centroService;

    // Constructor para inyectar el servicio de gestión del centro.
    public CentroWebController(CentroService centroService) {
        this.centroService = centroService;
    }

    // Muestra la pantalla con los datos generales del centro.
    @GetMapping
    public String mostrarCentro(HttpSession session, Model model) {

        // Recupera los datos del usuario autenticado.
        model.addAttribute(
                "nombreUsuario",
                session.getAttribute("nombreUsuario"));

        model.addAttribute(
                "perfil",
                session.getAttribute("perfil"));

        // Recupera los datos generales del centro.
        // Si todavía no existe ningún registro, el resultado será null.
        model.addAttribute(
                "centro",
                centroService.consultarDatosCentro());

        return "centro";
    }
}