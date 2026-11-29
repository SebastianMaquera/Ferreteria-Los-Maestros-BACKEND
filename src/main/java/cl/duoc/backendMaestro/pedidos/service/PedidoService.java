package cl.duoc.backendMaestro.pedidos.service;

import cl.duoc.backendMaestro.catalogo.model.Producto;
import cl.duoc.backendMaestro.catalogo.repository.ProductoRepository;
import cl.duoc.backendMaestro.pedidos.dto.PedidoDtos.*;
import cl.duoc.backendMaestro.pedidos.model.DetallePedido;
import cl.duoc.backendMaestro.pedidos.model.Pedido;
import cl.duoc.backendMaestro.pedidos.repository.PedidoRepository;
import cl.duoc.backendMaestro.usuarios.model.Usuario;
import cl.duoc.backendMaestro.usuarios.service.PerfilService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final PerfilService perfilService;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
            PerfilService perfilService) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.perfilService = perfilService;
    }

    @Transactional
    public PedidoResponse crear(String correoComprador, CrearPedidoRequest request) {
        Usuario usuario = perfilService.usuarioActual(correoComprador);
        Pedido pedido = new Pedido(usuario);

        for (ItemRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.codigoProducto())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "El producto " + item.codigoProducto() + " no existe."));

            // Regla de negocio: rechazar con 409 si el pedido supera el stock disponible
            if (item.cantidad() > producto.getStock()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "No hay stock suficiente de " + producto.getNombre()
                                + " (disponible: " + producto.getStock() + ").");
            }

            producto.setStock(producto.getStock() - item.cantidad());
            productoRepository.save(producto);
            pedido.agregarDetalle(new DetallePedido(producto, item.cantidad()));
        }

        return convertir(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> misPedidos(String correo) {
        Usuario usuario = perfilService.usuarioActual(correo);
        return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuario.getId())
                .stream().map(this::convertir).toList();
    }

    // Para ADMIN/VENDEDOR: todos los pedidos
    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAll().stream().map(this::convertir).toList();
    }

    private PedidoResponse convertir(Pedido p) {
        List<DetalleResponse> detalles = p.getDetalles().stream()
                .map(d -> new DetalleResponse(d.getProducto().getCodigo(), d.getProducto().getNombre(),
                        d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
                .toList();
        return new PedidoResponse(p.getId(), p.getEstado().name(), p.getTotal(), p.getFechaCreacion(), detalles);
    }
}