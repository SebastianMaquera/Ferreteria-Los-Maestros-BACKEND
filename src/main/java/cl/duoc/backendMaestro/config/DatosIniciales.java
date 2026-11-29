package cl.duoc.backendMaestro.config;

import cl.duoc.backendMaestro.usuarios.model.Region;
import cl.duoc.backendMaestro.usuarios.model.Rol;
import cl.duoc.backendMaestro.usuarios.model.Usuario;
import cl.duoc.backendMaestro.usuarios.repository.RegionRepository;
import cl.duoc.backendMaestro.usuarios.repository.RolRepository;
import cl.duoc.backendMaestro.usuarios.repository.UsuarioRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DatosIniciales implements CommandLineRunner {
    private static final List<String> ROLES = List.of("ADMIN", "VENDEDOR",
    "CLIENTE");
    private static final List<String> REGIONES = List.of(
        "Región de Coquimbo", "Región Metropolitana",
        "Región de Valparaíso", "Región del Biobío");

        private final RolRepository rolRepository;
        private final RegionRepository regionRepository;
        private final UsuarioRepository usuarioRepository;
        private final PasswordEncoder passwordEncoder;

        @Value("${app.admin.correo:}")
        private String adminCorreo;

        @Value("${app.admin.password:}")
        private String adminPassword;

        public DatosIniciales(RolRepository rolRepository, RegionRepository
        regionRepository,
        UsuarioRepository usuarioRepository, PasswordEncoder
        passwordEncoder) {
            this.rolRepository = rolRepository;
            this.regionRepository = regionRepository;
            this.usuarioRepository = usuarioRepository;
            this.passwordEncoder = passwordEncoder;
        }
    @Override
    @Transactional
    public void run(String... args) {
        ROLES.forEach(nombre -> rolRepository.findByNombreIgnoreCase(nombre)
        .orElseGet(() -> rolRepository.save(new Rol(nombre))));
        REGIONES.forEach(nombre ->
        regionRepository.findByNombreIgnoreCase(nombre)
        .orElseGet(() -> regionRepository.save(new Region(nombre))));
        if (!adminCorreo.isBlank() && !adminPassword.isBlank()
        && !usuarioRepository.existsByCorreoIgnoreCase(adminCorreo))
        {
        usuarioRepository.save(new Usuario(
        "11111111-1", "Administrador", "Sistema", adminCorreo,
        passwordEncoder.encode(adminPassword), "EMPRESA",
        rolRepository.findByNombreIgnoreCase("ADMIN").orElseThrow(),
        regionRepository.findByNombreIgnoreCase("Región de Coquimbo").orElseThrow()));
    }
    }
}
    
