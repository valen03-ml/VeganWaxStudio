package com.veganwaxstudio.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.veganwaxstudio.interceptor.AutorizacionInterceptor;

// Configuración de Spring MVC para registrar el interceptor de autorización.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Interceptor encargado de comprobar la autenticación y los permisos.
    private final AutorizacionInterceptor autorizacionInterceptor;

    // Constructor que recibe el interceptor gestionado por Spring.
    public WebConfig(AutorizacionInterceptor autorizacionInterceptor) {
        this.autorizacionInterceptor = autorizacionInterceptor;
    }

    // Registra las rutas que deben comprobar la autenticación y los permisos.
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(autorizacionInterceptor)

                // Protege las páginas web y las rutas de la API.
                .addPathPatterns("/**")

                // Excluye las rutas que no requieren autenticación.
                .excludePathPatterns(
                        "/login",
                        "/api/auth/login",
                        "/api/auth/logout",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/webjars/**",
                        "/favicon.ico"
                );
    }
}