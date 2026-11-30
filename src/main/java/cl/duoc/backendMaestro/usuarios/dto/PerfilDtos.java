package cl.duoc.backendMaestro.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class PerfilDtos {

    private PerfilDtos() {
    }

    public record ActualizarPerfilRequest(
            @NotBlank @Size(max = 80) String nombre,
            @NotBlank @Size(max = 80) String apellido,
            @NotBlank String region,
            @NotBlank String tipoCliente) {
    }
}
