package com.teba.controller;

import com.teba.service.UsuarioService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    @Value("${spring.datasource.url:jdbc:h2:file:./data/teba_db}")
    private String datasourceUrl;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listarTodos());
        return "usuarios";
    }

    @PostMapping("/crear")
    public String crear(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String rol,
                        @RequestParam String nombreCompleto,
                        @RequestParam String cargo,
                        RedirectAttributes redir) {
        try {
            service.crear(username, password, rol, nombreCompleto, cargo);
            redir.addFlashAttribute("exito", "Usuario '" + username + "' creado correctamente.");
        } catch (Exception e) {
            redir.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/password")
    public String cambiarPassword(@PathVariable Long id,
                                  @RequestParam String passwordActual,
                                  @RequestParam String passwordNuevo,
                                  @RequestParam String passwordConfirm,
                                  @AuthenticationPrincipal UserDetails user,
                                  RedirectAttributes redir) {
        if (!passwordNuevo.equals(passwordConfirm)) {
            redir.addFlashAttribute("error", "Las contraseñas nuevas no coinciden.");
            return "redirect:/usuarios";
        }
        if (passwordNuevo.length() < 6) {
            redir.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            return "redirect:/usuarios";
        }
        try {
            service.cambiarPassword(id, passwordActual, passwordNuevo);
            redir.addFlashAttribute("exito", "Contraseña actualizada correctamente.");
        } catch (Exception e) {
            redir.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/perfil")
    public String actualizarPerfil(@PathVariable Long id,
                                   @RequestParam String nombreCompleto,
                                   @RequestParam String cargo,
                                   @RequestParam String rol,
                                   RedirectAttributes redir) {
        try {
            service.actualizarPerfil(id, nombreCompleto, cargo, rol);
            redir.addFlashAttribute("exito", "Perfil actualizado.");
        } catch (Exception e) {
            redir.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redir) {
        try {
            service.toggleActivo(id);
            redir.addFlashAttribute("exito", "Estado del usuario actualizado.");
        } catch (Exception e) {
            redir.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails user,
                           RedirectAttributes redir) {
        try {
            com.teba.model.Usuario u = service.buscarPorId(id);
            if (u.getUsername().equals(user.getUsername())) {
                redir.addFlashAttribute("error", "No puedes eliminar tu propio usuario.");
                return "redirect:/usuarios";
            }
            service.eliminar(id);
            redir.addFlashAttribute("exito", "Usuario eliminado.");
        } catch (Exception e) {
            redir.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    // ── Respaldo de base de datos ─────────────────────────────────────
    @GetMapping("/backup/bd")
    public ResponseEntity<ByteArrayResource> descargarBd() {
        try {
            Path dbPath = resolverRutaBd();
            if (!Files.exists(dbPath)) {
                // Log para diagnóstico
                org.slf4j.LoggerFactory.getLogger(getClass())
                    .error("BD no encontrada en: {} | user.dir: {} | datasource: {}",
                        dbPath, System.getProperty("user.dir"), datasourceUrl);
                return ResponseEntity.notFound().build();
            }
            byte[] bytes = Files.readAllBytes(dbPath);
            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
            String filename = "teba_db_backup_" + fecha + ".mv.db";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private Path resolverRutaBd() {
        try {
            String url = datasourceUrl;
            // Quitar parametros despues de ;
            if (url.contains(";")) url = url.substring(0, url.indexOf(";"));
            // Quitar prefijo jdbc:h2:file: (case insensitive)
            url = url.replaceFirst("(?i)jdbc:h2:file:", "").replace("\"", "").trim();
            // Agregar extension .mv.db si no la tiene
            if (!url.endsWith(".mv.db")) url = url + ".mv.db";

            // Resolver ruta relativa desde user.dir
            Path p = Paths.get(url.replace("/", java.io.File.separator));
            if (!p.isAbsolute()) {
                p = Paths.get(System.getProperty("user.dir")).resolve(p).normalize();
            }
            if (Files.exists(p)) return p;

            // Si no existe, buscar en rutas alternativas
            String[] alternativas = {
                System.getProperty("user.dir") + java.io.File.separator + "data" + java.io.File.separator + "teba_db.mv.db",
                "data" + java.io.File.separator + "teba_db.mv.db",
                "." + java.io.File.separator + "data" + java.io.File.separator + "teba_db.mv.db"
            };
            for (String alt : alternativas) {
                Path altPath = Paths.get(alt).toAbsolutePath().normalize();
                if (Files.exists(altPath)) return altPath;
            }
            return p; // devolver aunque no exista para mostrar ruta en error
        } catch (Exception e) {
            return Paths.get(System.getProperty("user.dir"), "data", "teba_db.mv.db");
        }
    }
}
