package cl.duoc.backendMaestro.pedidos.controller;

import cl.duoc.backendMaestro.pedidos.dto.PedidoDtos.*;
import cl.duoc.backendMaestro.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/pedidos")
public class PedidoAdminController {

    private final PedidoService pedidoService;

    public PedidoAdminController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public List<PedidoResponse> listarTodos() {
        return pedidoService.listarTodos();
    }

    @PutMapping("/{id}/estado")
    public PedidoResponse actualizarEstado(@PathVariable Long id, @Valid @RequestBody CambiarEstadoRequest request) {
        return pedidoService.actualizarEstado(id, request.estado());
    }

    @GetMapping("/reportes")
    public ReportesResponse obtenerReportes() {
        return pedidoService.obtenerReportes();
    }
}
