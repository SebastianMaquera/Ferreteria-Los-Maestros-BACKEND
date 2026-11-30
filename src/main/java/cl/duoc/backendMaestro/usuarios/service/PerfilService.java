package cl.duoc.backendMaestro.usuarios.service;

import cl.duoc.backendMaestro.usuarios.dto.AuthDtos.UsuarioResponse;
import cl.duoc.backendMaestro.usuarios.dto.PerfilDtos.ActualizarPerfilRequest;
import cl.duoc.backendMaestro.usuarios.model.Region;
import cl.duoc.backendMaestro.usuarios.model.Usuario;
import cl.duoc.backendMaestro.usuarios.repository.RegionRepository;
import cl.duoc.backendMaestro.usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final RegionRepository regionRepository;

    public PerfilService(UsuarioRepository usuarioRepository, RegionRepository regionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.regionRepository = regionRepository;
    }

    @Transactional(readOnly = true)
    public Usuario usuarioActual(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "La sesión no corresponde a un usuario activo."));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse verPerfil(String correo) {
        return convertir(usuarioActual(correo));
    }

    @Transactional
    public UsuarioResponse actualizarPerfil(String correo, ActualizarPerfilRequest request) {
        Usuario usuario = usuarioActual(correo);
        Region region = regionRepository.findByNombreIgnoreCase(request.region())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "La región indicada no existe."));

        usuario.actualizarPerfil(
                request.nombre(),
                request.apellido(),
                request.tipoCliente(),
                region);

        return convertir(usuarioRepository.save(usuario));
    }

    private UsuarioResponse convertir(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getRun(),
                u.getNombre(),
                u.getApellido(),
                u.getCorreo(),
                u.getRol(),
                u.getRegion().getNombre(),
                u.getTipoCliente(),
                u.isActivo());
    }
}
