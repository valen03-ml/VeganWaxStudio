package com.veganwaxstudio.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// Interceptor encargado de controlar el acceso según la autenticación, el perfil y la operación solicitada.
@Component
public class AutorizacionInterceptor implements HandlerInterceptor {

    // Comprueba la autenticación y los permisos antes de procesar cada petición protegida.
    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // Recupera la sesión existente sin crear una nueva.
        HttpSession session = request.getSession(false);

        // Comprueba que el usuario ha iniciado sesión.
        if (session == null || session.getAttribute("perfil") == null) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Es necesario iniciar sesion.");
            return false;
        }

        // Recupera el perfil, la ruta y el método HTTP de la petición.
        String perfil = (String) session.getAttribute("perfil");
        String ruta = request.getRequestURI();
        String metodo = request.getMethod();

        // Comprueba si el perfil tiene permiso para acceder a la ruta solicitada.
        if (!tienePermiso(perfil, ruta, metodo)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para realizar esta operacion.");
            return false;
        }

        // Permite continuar con la petición cuando se cumplen los permisos.
        return true;
    }

    // Determina si la petición corresponde a la API o a una página web.
    private boolean tienePermiso(String perfil, String ruta, String metodo) {

        // Comprueba los permisos específicos de las rutas de la API.
        if (ruta.startsWith("/api/")) {
            return tienePermisoApi(perfil, ruta, metodo);
        }

        // Comprueba los permisos de acceso a las páginas web.
        return tienePermisoWeb(perfil, ruta, metodo);
    }

    // Comprueba los permisos de acceso a las operaciones de la API.
    private boolean tienePermisoApi(String perfil, String ruta, String metodo) {

        // El Jefe tiene acceso a todas las operaciones de la API.
        if ("Jefe".equalsIgnoreCase(perfil)) {
            return true;
        }

        // El Encargado puede consultar y gestionar productos,
        // materiales, proveedores y servicios de depilación.
        if ("Encargado".equalsIgnoreCase(perfil)) {

            if (ruta.startsWith("/api/productos")
                    || ruta.startsWith("/api/categorias-productos")
                    || ruta.startsWith("/api/materiales")
                    || ruta.startsWith("/api/proveedores")
                    || ruta.startsWith("/api/servicios-depilacion")) {
                return true;
            }

            // Puede consultar ventas y registrar nuevas ventas.
            if (ruta.startsWith("/api/ventas")) {
                return metodo.equals("GET") || metodo.equals("POST");
            }

            // Puede consultar informes y estadísticas.
            return ruta.startsWith("/api/informes")
                    && metodo.equals("GET");
        }

        // El Recepcionista puede consultar productos,
        // servicios de depilación e informes.
        if ("Recepcionista".equalsIgnoreCase(perfil)) {

            if (ruta.startsWith("/api/productos")
                    || ruta.startsWith("/api/servicios-depilacion")
                    || ruta.startsWith("/api/informes")) {
                return metodo.equals("GET");
            }

            // Puede consultar ventas y registrar nuevas ventas.
            if (ruta.startsWith("/api/ventas")) {
                return metodo.equals("GET") || metodo.equals("POST");
            }
        }

        // Deniega las operaciones que no están autorizadas.
        return false;
    }

    // Comprueba los permisos de acceso a las páginas de la interfaz web.
    private boolean tienePermisoWeb(String perfil, String ruta, String metodo) {

        // El Jefe puede acceder a todas las páginas web.
        if ("Jefe".equalsIgnoreCase(perfil)) {
            return true;
        }

        // Todos los perfiles autenticados pueden cerrar su propia sesión.
        if (ruta.equals("/logout") && metodo.equals("POST")) {
            return true;
        }

        // Todos los perfiles autenticados pueden acceder a la página de inicio.
        if (metodo.equals("GET")
                && (ruta.equals("/")
                || ruta.equals("/inicio")
                || ruta.equals("/inicio/"))) {
            return true;
        }

        // El Encargado puede acceder a productos, materiales y servicios.
        if ("Encargado".equalsIgnoreCase(perfil)) {

            if (metodo.equals("GET")
                    && (ruta.equals("/productos")
                    || ruta.equals("/materiales")
                    || ruta.equals("/servicios-depilacion"))) {
                return true;
            }

            // Puede consultar las páginas de ventas e informes.
            if (metodo.equals("GET")
                    && (ruta.equals("/ventas")
                    || ruta.equals("/informes"))) {
                return true;
            }
        }

        // El Recepcionista puede consultar productos y servicios.
        if ("Recepcionista".equalsIgnoreCase(perfil)) {

            if (metodo.equals("GET")
                    && (ruta.equals("/productos")
                    || ruta.equals("/servicios-depilacion")
                    || ruta.equals("/ventas")
                    || ruta.equals("/informes"))) {
                return true;
            }
        }

        // Deniega las páginas y operaciones que no están autorizadas.
        return false;
    }
}
