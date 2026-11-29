package cl.duoc.backendMaestro.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class PedidoDtos {
    private PedidoDtos() {}

    public record ItemRequest(@NotBlank String codigoProducto, @Positive(message = "La cantidad debe ser mayor a 0.") int cantidad) {}

    public record CrearPedidoRequest(@NotEmpty(message = "El pedido debe tener al menos un producto.") @Valid List<ItemRequest> items) {}

    public record DetalleResponse(String codigoProducto, String nombreProducto, int cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {}

    public record PedidoResponse(Long id, String estado, BigDecimal total, LocalDateTime fechaCreacion, List<DetalleResponse> detalles) {}
}