package com.teba.service;

import com.teba.model.Usuario;
import com.teba.repository.UsuarioRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    // Usuario maestro — nunca se puede modificar ni eliminar
    // Configurable via: TEBA_MASTER_USER y TEBA_MASTER_PASS (variables de entorno)
    // o teba.master.user y teba.master.pass en application.properties
    public static final String MASTER_USER = System.getenv().getOrDefault(
        "TEBA_MASTER_USER",
        System.getProperty("teba.master.user", "admin_teba")
    );

    private String getMasterPassword() {
        return System.getenv().getOrDefault(
            "TEBA_MASTER_PASS",
            System.getProperty("teba.master.pass", "changeme_on_deploy")
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Primero intentar en BD
        var opt = repo.findByUsername(username.toLowerCase().trim());
        if (opt.isPresent()) {
            Usuario u = opt.get();
            if (!u.isActivo()) throw new UsernameNotFoundException("Usuario inactivo");
            return org.springframework.security.core.userdetails.User.builder()
                .username(u.getUsername())
                .password(u.getPassword())
                .authorities(new SimpleGrantedAuthority("ROLE_" + u.getRol()))
                .build();
        }
        // Si no está en BD, verificar si es el usuario maestro
        if (MASTER_USER.equalsIgnoreCase(username)) {
            return org.springframework.security.core.userdetails.User.builder()
                .username(MASTER_USER)
                .password(encoder.encode(getMasterPassword()))
                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                .build();
        }
        throw new UsernameNotFoundException("Usuario no encontrado: " + username);
    }

    public List<Usuario> listarTodos() { return repo.findAll(); }

    public Usuario buscarPorId(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Transactional
    public void crear(String username, String password, String rol,
                      String nombreCompleto, String cargo) {
        if (repo.existsByUsername(username))
            throw new IllegalArgumentException("El usuario '" + username + "' ya existe");
        Usuario u = new Usuario();
        u.setUsername(username.toLowerCase().trim());
        u.setPassword(encoder.encode(password));
        u.setRol(rol);
        u.setNombreCompleto(nombreCompleto);
        u.setCargo(cargo);
        u.setActivo(true);
        repo.save(u);
    }

    @Transactional
    public void cambiarPassword(Long id, String passwordActual, String passwordNuevo) {
        Usuario u = buscarPorId(id);
        if (MASTER_USER.equalsIgnoreCase(u.getUsername()))
            throw new IllegalArgumentException("El usuario maestro no se puede modificar.");
        if (!encoder.matches(passwordActual, u.getPassword()))
            throw new IllegalArgumentException("La contraseña actual es incorrecta");
        u.setPassword(encoder.encode(passwordNuevo));
        repo.save(u);
    }

    @Transactional
    public void actualizarPerfil(Long id, String nombreCompleto, String cargo, String rol) {
        Usuario u = buscarPorId(id);
        if (MASTER_USER.equalsIgnoreCase(u.getUsername()))
            throw new IllegalArgumentException("El usuario maestro no se puede modificar.");
        u.setNombreCompleto(nombreCompleto);
        u.setCargo(cargo);
        u.setRol(rol);
        repo.save(u);
    }

    @Transactional
    public void toggleActivo(Long id) {
        Usuario u = buscarPorId(id);
        if (MASTER_USER.equalsIgnoreCase(u.getUsername()))
            throw new IllegalArgumentException("El usuario maestro no se puede desactivar.");
        u.setActivo(!u.isActivo());
        repo.save(u);
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario u = buscarPorId(id);
        if (MASTER_USER.equalsIgnoreCase(u.getUsername()))
            throw new IllegalArgumentException("El usuario maestro no se puede eliminar.");
        repo.deleteById(id);
    }

    /** Inicializa usuarios por defecto si la tabla está vacía */
    @Transactional
    public void inicializarDefaults() {
        if (repo.count() == 0) {
            // Contraseñas configurables via variables de entorno
            String passAdmin = System.getenv().getOrDefault("TEBA_ADMIN_PASS", "teba2024");
            crear("admin",      passAdmin, "ADMIN", "Administrador",         "Director");
            crear("secretaria", passAdmin, "USER",  "Secretaria del Plantel","Secretaria");
        }
    }

    public boolean esMaestro(String username) {
        return MASTER_USER.equalsIgnoreCase(username);
    }
}
