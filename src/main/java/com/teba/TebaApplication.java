package com.teba;

import com.teba.service.CalificacionService;
import com.teba.service.UsuarioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Sistema de Inscripciones — Telebachillerato Nuevo Ixcatlán
 * Clave: 30ETH0473K | Playa Vicente, Veracruz
 *
 * Desarrollado por: Felipe Norberto Marcelino
 * Ing. en Sistemas Computacionales
 * © 2026 — Todos los derechos reservados.
 */

@SpringBootApplication
public class TebaApplication {
    public static void main(String[] args) {
        SpringApplication.run(TebaApplication.class, args);
    }

    @Bean
    CommandLineRunner init(CalificacionService calService, UsuarioService usuarioService) {
        return args -> {
            calService.inicializarCriteriosPorDefecto();
            usuarioService.inicializarDefaults();
        };
    }
}
