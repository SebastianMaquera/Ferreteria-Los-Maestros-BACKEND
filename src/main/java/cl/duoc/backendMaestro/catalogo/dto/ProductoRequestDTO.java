package cl.duoc.backendMaestro.catalogo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductoRequestDTO(
    @Size(max = 20) String codigo,
    @NotBlank(message = "El nombre es obligatorio.") @Size(max = 150)
    String nombre,
    @NotBlank(message = "La categoría es obligatoria.") @Size(max = 80)
    String categoria,
    @Size(max = 80) String subcategoria,
    @Size(max = 80) String marca,
    @NotBlank(message = "La unidad es obligatoria.") @Size(max = 40)
    String unidad,
    @PositiveOrZero BigDecimal precioCompra, 
    @NotNull(message = "El precio es obligatorio.") @Positive(message = "El precio debe ser mayor a 0.") BigDecimal precioVenta,
    @NotNull(message = "El stock es obligatorio.")
    @PositiveOrZero(message = "El stock no puede ser negativo.") Integer stock,
    @PositiveOrZero Integer stockMinimo, 
    boolean destacado,
    @Size(max = 500) String imagen) {}