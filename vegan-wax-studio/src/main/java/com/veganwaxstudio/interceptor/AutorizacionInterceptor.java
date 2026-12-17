package com.veganwaxstudio.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Interceptor encargado de controlar el acceso según la autenticación, el perfil y la operación solicitada.
@Component
public class AutorizacionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // Recupera la sesión existente sin crear una nueva.
        HttpSession session = request.getSession(false);

        // Bloquea el acceso si el usuario no ha iniciado sesión.
        if (session == null || session.getAttribute("perfil") == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Es necesario iniciar sesion.");
            return false;
        }

        // Recupera el perfil del usuario autenticado.
        String perfil = (String) session.getAttribute("perfil");

        // Recupera la ruta y el método de la petición.
        String ruta = request.getRequestURI();
        String metodo = request.getMethod();

        // Comprueba si el perfil tiene permiso para realizar la operación.
        if (!tienePermiso(perfil, ruta, metodo)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para realizar esta operacion.");
            return false;
        }

        return true;
    }

    // Comprueba los permisos según se trate de una petición API o web.
    private boolean tienePermiso(String perfil, String ruta, String metodo) {
        if (ruta.startsWith("/api/")) {
            return tienePermisoApi(perfil, ruta, metodo);
        }

        return tienePermisoWeb(perfil, ruta, metodo);
    }

    // Comprueba los permisos para las operaciones de la API.
    private boolean tienePermisoApi(String perfil, String ruta, String metodo) {

        // El Jefe tiene acceso a todas las operaciones.
        if ("Jefe".equalsIgnoreCase(perfil)) {
            return true;
        }

        // Permisos del Encargado.
        if ("Encargado".equalsIgnoreCase(perfil)) {

            if (ruta.startsWith("/api/productos")
                    || ruta.startsWith("/api/categorias-productos")
                    || ruta.startsWith("/api/materiales")
                    || ruta.startsWith("/api/proveedores")
                    || ruta.startsWith("/api/servicios-depilacion")) {
                return true;
            }

            // Puede consultar, registrar, modificar y eliminar ventas.
            if (ruta.startsWith("/api/ventas")) {
                return metodo.equals("GET")
                        || metodo.equals("POST")
                        || metodo.equals("PUT")
                        || metodo.equals("DELETE");
            }

            // Puede consultar informes y estadísticas.
            return ruta.startsWith("/api/informes")
                    && metodo.equals("GET");
        }

        // Permisos del Recepcionista.
        if ("Recepcionista".equalsIgnoreCase(perfil)) {

            // Solo puede consultar productos, servicios e informes.
            if (ruta.startsWith("/api/productos")
                    || ruta.startsWith("/api/servicios-depilacion")
                    || ruta.startsWith("/api/informes")) {
                return metodo.equals("GET");
            }

            // Puede consultar, registrar, modificar y solicitar la eliminación de ventas.
            // La comprobación de propiedad se realiza en VentaService.
            if (ruta.startsWith("/api/ventas")) {
                return metodo.equals("GET")
                        || metodo.equals("POST")
                        || metodo.equals("PUT")
                        || metodo.equals("DELETE");
            }
        }

        // Deniega cualquier operación no contemplada.
        return false;
    }

    // Comprueba los permisos para las páginas web.
    private boolean tienePermisoWeb(String perfil, String ruta, String metodo) {

        // El Jefe tiene acceso a todas las páginas y operaciones.
        if ("Jefe".equalsIgnoreCase(perfil)) {
            return true;
        }

        // Todos los perfiles autenticados pueden cerrar sesión.
        if (ruta.equals("/logout") && metodo.equals("POST")) {
            return true;
        }

        // Todos los perfiles pueden acceder a la página de inicio.
        if (metodo.equals("GET")
                && (ruta.equals("/")
                || ruta.equals("/inicio")
                || ruta.equals("/inicio/"))) {
            return true;
        }

        // Permisos del Encargado.
        if ("Encargado".equalsIgnoreCase(perfil)) {

            if (metodo.equals("GET")
                    && (ruta.equals("/productos")
                    || ruta.equals("/materiales")
                    || ruta.equals("/servicios-depilacion"))) {
                return true;
            }

            if (metodo.equals("GET")
                    && (ruta.equals("/ventas")
                    || ruta.equals("/informes"))) {
                return true;
            }
        }

        // Permisos del Recepcionista.
        if ("Recepcionista".equalsIgnoreCase(perfil)) {

            if (metodo.equals("GET")
                    && (ruta.equals("/productos")
                    || ruta.equals("/servicios-depilacion")
                    || ruta.equals("/ventas")
                    || ruta.equals("/informes"))) {
                return true;
            }
        }

        // Deniega cualquier operación no contemplada.
        return false;
    }
}