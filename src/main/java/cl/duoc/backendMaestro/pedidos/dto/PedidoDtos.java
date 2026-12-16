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

    public record ItemRequest(
            @NotBlank String codigoProducto,
            @Positive(message = "La cantidad debe ser mayor a 0.") int cantidad) {}

    public record CrearPedidoRequest(
            @NotEmpty(message = "El pedido debe tener al menos un producto.") @Valid List<ItemRequest> items,
            String modalidadEntrega,
            String direccionEntrega,
            String comunaEntrega,
            String metodoPago) {}

    public record CambiarEstadoRequest(@NotBlank String estado) {}

    public record DetalleResponse(
            String codigoProducto,
            String nombreProducto,
            int cantidad,
            BigDecimal precioUnitario,
            BigDecimal subtotal) {}

    public record PedidoResponse(
            Long id,
            String clienteNombre,
            String clienteCorreo,
            String tipoCliente,
            String estado,
            String modalidadEntrega,
            String direccionEntrega,
            String comunaEntrega,
            String metodoPago,
            boolean pagoPendiente,
            BigDecimal total,
            LocalDateTime fechaCreacion,
            List<DetalleResponse> detalles) {}

    public record ProductoVendidoResponse(
            String codigoProducto,
            String nombreProducto,
            long unidadesVendidas,
            BigDecimal montoTotal) {}

    public record ClienteResumenResponse(
            Long clienteId,
            String clienteNombre,
            String clienteCorreo,
            String tipoCliente,
            long totalPedidos,
            BigDecimal montoComprado,
            BigDecimal saldoCuentaCorriente) {}

    public record ReportesResponse(
            long totalPedidos,
            BigDecimal ventasTotales,
            BigDecimal saldoPendienteGlobal,
            List<ProductoVendidoResponse> masVendidos,
            List<ClienteResumenResponse> historialClientes) {}
}
