package com.veganwaxstudio.config;

import javax.sql.DataSource;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import com.veganwaxstudio.repository.ServicioDepilacionRepository;

// Clase encargada de cargar los servicios iniciales al arrancar la aplicación.
@Configuration
public class ServicioDepilacionInitializer {

    @Bean
    public CommandLineRunner inicializarServicios(
            ServicioDepilacionRepository servicioRepository,
            DataSource dataSource) {

        return args -> {

            // Comprueba si ya existen servicios en la base de datos.
            if (servicioRepository.count() > 0) {
                return;
            }

            // Carga el catálogo inicial desde el archivo SQL.
            ResourceDatabasePopulator populator =
                    new ResourceDatabasePopulator(
                            new ClassPathResource("servicios_depilacion.sql"));

            populator.execute(dataSource);
        };
    }
}
