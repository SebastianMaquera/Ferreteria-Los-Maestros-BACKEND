package cl.duoc.backendMaestro.pedidos.controller;

import cl.duoc.backendMaestro.pedidos.dto.PedidoDtos.CrearPedidoRequest;
import cl.duoc.backendMaestro.pedidos.dto.PedidoDtos.PedidoResponse;
import cl.duoc.backendMaestro.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CrearPedidoRequest request) {
        PedidoResponse creado = pedidoService.crear(jwt.getSubject(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @GetMapping("/mios")
    public List<PedidoResponse> misPedidos(@AuthenticationPrincipal Jwt jwt) {
        return pedidoService.misPedidos(jwt.getSubject());
    }

    @GetMapping("/cuenta-corriente")
    public Map<String, Object> miCuentaCorriente(@AuthenticationPrincipal Jwt jwt) {
        BigDecimal saldo = pedidoService.saldoCuentaCorriente(jwt.getSubject());
        return Map.of("saldoPendiente", saldo, "condicion", "Pago pendiente a fin de mes");
    }
}
