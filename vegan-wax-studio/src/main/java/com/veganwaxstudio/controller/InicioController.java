package com.veganwaxstudio.controller;

// Importa la clase que permite acceder a los datos de la petición HTTP.
import jakarta.servlet.http.HttpSession;

// Importa la clase que permite enviar datos a las plantillas Thymeleaf.
import org.springframework.ui.Model;

// Importa la anotación que identifica esta clase como controlador web.
import org.springframework.stereotype.Controller;

// Importa la anotación para definir las rutas HTTP.
import org.springframework.web.bind.annotation.GetMapping;

// Importa la anotación para establecer la ruta principal del controlador.
import org.springframework.web.bind.annotation.RequestMapping;

// Controlador encargado de gestionar la pantalla de inicio de la aplicación.
@Controller
@RequestMapping("/inicio")
public class InicioController {

    // Muestra la página principal con los datos del usuario autenticado.
    @GetMapping
    public String mostrarInicio(HttpSession session, Model model) {

        // Recupera el nombre del usuario almacenado durante el inicio de sesión.
        String nombreUsuario = (String) session.getAttribute("nombreUsuario");

        // Recupera el perfil del usuario almacenado en la sesión.
        String perfil = (String) session.getAttribute("perfil");

        // Envía el nombre de usuario a la plantilla Thymeleaf.
        model.addAttribute("nombreUsuario", nombreUsuario);

        // Envía el perfil a la plantilla Thymeleaf.
        model.addAttribute("perfil", perfil);

        // Devuelve el nombre de la plantilla HTML que Thymeleaf debe representar.
        return "inicio";
    }
}
