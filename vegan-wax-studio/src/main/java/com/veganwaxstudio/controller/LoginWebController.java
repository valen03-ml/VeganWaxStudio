package com.veganwaxstudio.controller;

// Importa las clases necesarias para gestionar las peticiones HTTP.
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

// Importa las clases necesarias para gestionar el modelo de Thymeleaf.
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

// Importa las anotaciones para definir las rutas y recibir los datos del formulario.
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// Importa las clases de la entidad y del servicio de usuarios.
import com.veganwaxstudio.entity.Usuario;
import com.veganwaxstudio.service.UsuarioService;

// Importa Optional para gestionar la búsqueda del usuario.
import java.util.Optional;

// Controlador encargado de gestionar el inicio y cierre de sesión desde el navegador.
@Controller
public class LoginWebController {

    // Servicio encargado de consultar usuarios y verificar sus credenciales.
    private final UsuarioService usuarioService;

    // Constructor que recibe el servicio de usuarios.
    public LoginWebController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Muestra el formulario de inicio de sesión.
    @GetMapping("/login")
    public String mostrarLogin(HttpSession session) {

        // Si el usuario ya tiene una sesión iniciada, lo redirige al inicio.
        if (session.getAttribute("perfil") != null) {
            return "redirect:/inicio";
        }

        // Muestra la plantilla del formulario de inicio de sesión.
        return "login";
    }

    // Procesa las credenciales introducidas en el formulario web.
    @PostMapping("/login")
    public String iniciarSesion(
            @RequestParam String nombreUsuario,
            @RequestParam String password,
            HttpServletRequest request,
            Model model) {

        // Comprueba que se han introducido los campos obligatorios.
        if (nombreUsuario.isBlank() || password.isBlank()) {
            model.addAttribute("error", "Debes introducir el usuario y la contraseña.");
            return "login";
        }

        // Comprueba que las credenciales introducidas son correctas.
        boolean credencialesCorrectas = usuarioService.verificarCredenciales(
                nombreUsuario,
                password);

        // Si las credenciales no son correctas, muestra un mensaje de error.
        if (!credencialesCorrectas) {
            model.addAttribute("error", "Usuario o contraseña incorrectos.");
            return "login";
        }

        // Busca los datos del usuario autenticado.
        Optional<Usuario> usuarioEncontrado = usuarioService.buscarPorNombreUsuario(nombreUsuario);

        // Comprueba que el usuario existe.
        if (usuarioEncontrado.isEmpty()) {
            model.addAttribute("error", "No se ha podido identificar al usuario.");
            return "login";
        }

        // Recupera la información del usuario.
        Usuario usuario = usuarioEncontrado.get();

        // Crea la sesión del usuario.
        HttpSession session = request.getSession();

        // Cambia el identificador de sesión para proteger la autenticación.
        request.changeSessionId();

        // Guarda el identificador del usuario en la sesión.
        session.setAttribute("usuarioId", usuario.getId());

        // Guarda el nombre de usuario en la sesión.
        session.setAttribute("nombreUsuario", usuario.getNombreUsuario());

        // Guarda el perfil del usuario en la sesión.
        session.setAttribute("perfil", usuario.getPerfil().getNombre());

        // Redirige al usuario autenticado a la página principal.
        return "redirect:/inicio";
    }

    // Permite cerrar la sesión desde la interfaz web.
    @PostMapping("/logout")
    public String cerrarSesion(HttpServletRequest request) {

        // Recupera la sesión existente sin crear una nueva.
        HttpSession session = request.getSession(false);

        // Comprueba si existe una sesión activa.
        if (session != null) {

            // Invalida la sesión para cerrar el acceso del usuario.
            session.invalidate();
        }

        // Redirige al formulario de inicio de sesión indicando que se ha cerrado la sesión.
        return "redirect:/login?logout";
    }
}