package cl.duoc.backendMaestro.pedidos.service;

import cl.duoc.backendMaestro.catalogo.model.Producto;
import cl.duoc.backendMaestro.catalogo.repository.ProductoRepository;
import cl.duoc.backendMaestro.pedidos.dto.PedidoDtos.*;
import cl.duoc.backendMaestro.pedidos.model.DetallePedido;
import cl.duoc.backendMaestro.pedidos.model.EstadoPedido;
import cl.duoc.backendMaestro.pedidos.model.Pedido;
import cl.duoc.backendMaestro.pedidos.repository.PedidoRepository;
import cl.duoc.backendMaestro.usuarios.model.Usuario;
import cl.duoc.backendMaestro.usuarios.service.PerfilService;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PedidoService {

    private static final Set<String> ZONAS_COBERTURA_LA_SERENA = Set.of(
            "la serena", "coquimbo", "las companias", "las compañías", "penuelas", "peñuelas", "tierras blancas");

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final PerfilService perfilService;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
            PerfilService perfilService) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.perfilService = perfilService;
    }

    public boolean estaEnCobertura(String comuna) {
        if (comuna == null || comuna.isBlank()) return false;
        return ZONAS_COBERTURA_LA_SERENA.contains(comuna.trim().toLowerCase(Locale.ROOT));
    }

    @Transactional
    public PedidoResponse crear(String correoComprador, CrearPedidoRequest request) {
        Usuario usuario = perfilService.usuarioActual(correoComprador);
        Pedido pedido = new Pedido(usuario);

        String modalidad = (request.modalidadEntrega() == null || request.modalidadEntrega().isBlank())
                ? "RETIRO" : request.modalidadEntrega().trim().toUpperCase(Locale.ROOT);
        pedido.setModalidadEntrega(modalidad);

        if ("DESPACHO".equals(modalidad)) {
            if (request.direccionEntrega() == null || request.direccionEntrega().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Debes ingresar la dirección de obra para despacho.");
            }
            if (!estaEnCobertura(request.comunaEntrega())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "La comuna indicada está fuera de la zona de cobertura de despacho en La Serena / Coquimbo.");
            }
            pedido.setDireccionEntrega(request.direccionEntrega().trim());
            pedido.setComunaEntrega(request.comunaEntrega().trim());
        } else {
            pedido.setDireccionEntrega("Retiro en tienda: Av. Balmaceda 2450, La Serena");
            pedido.setComunaEntrega("La Serena");
        }

        String metodo = (request.metodoPago() == null || request.metodoPago().isBlank())
                ? "CONTADO" : request.metodoPago().trim().toUpperCase(Locale.ROOT);

        if ("CUENTA_CORRIENTE".equals(metodo)) {
            boolean esContratista = usuario.getTipoCliente() != null
                    && usuario.getTipoCliente().toUpperCase(Locale.ROOT).contains("CONTRATISTA");
            if (!esContratista) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "Solo clientes con perfil Contratista habilitado pueden operar con Cuenta Corriente a fin de mes.");
            }
            pedido.setMetodoPago("CUENTA_CORRIENTE");
            pedido.setPagoPendiente(true);
        } else {
            pedido.setMetodoPago("CONTADO");
            pedido.setPagoPendiente(false);
        }

        for (ItemRequest item : request.items()) {
            Producto producto = productoRepository.findById(item.codigoProducto())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "El producto " + item.codigoProducto() + " no existe."));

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

    @Transactional(readOnly = true)
    public BigDecimal saldoCuentaCorriente(String correo) {
        Usuario usuario = perfilService.usuarioActual(correo);
        return pedidoRepository.findByUsuarioIdOrderByFechaCreacionDesc(usuario.getId()).stream()
                .filter(p -> p.isPagoPendiente() && p.getEstado() != EstadoPedido.ANULADO)
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listarTodos() {
        return pedidoRepository.findAll().stream()
                .sorted(Comparator.comparing(Pedido::getFechaCreacion).reversed())
                .map(this::convertir)
                .toList();
    }

    @Transactional
    public PedidoResponse actualizarEstado(Long id, String nuevoEstadoStr) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido no encontrado."));
        EstadoPedido nuevoEstado;
        try {
            nuevoEstado = EstadoPedido.valueOf(nuevoEstadoStr.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de pedido inválido: " + nuevoEstadoStr);
        }
        if (nuevoEstado == EstadoPedido.ANULADO && pedido.getEstado() != EstadoPedido.ANULADO) {
            for (DetallePedido d : pedido.getDetalles()) {
                Producto prod = d.getProducto();
                prod.setStock(prod.getStock() + d.getCantidad());
                productoRepository.save(prod);
            }
            pedido.setPagoPendiente(false);
        }
        pedido.setEstado(nuevoEstado);
        return convertir(pedidoRepository.save(pedido));
    }

    @Transactional(readOnly = true)
    public ReportesResponse obtenerReportes() {
        List<Pedido> todos = pedidoRepository.findAll();
        List<Pedido> validos = todos.stream().filter(p -> p.getEstado() != EstadoPedido.ANULADO).toList();

        BigDecimal ventasTotales = validos.stream()
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoPendienteGlobal = validos.stream()
                .filter(Pedido::isPagoPendiente)
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, long[]> unidadesPorProd = new HashMap<>();
        Map<String, BigDecimal> montoPorProd = new HashMap<>();
        Map<String, String> nombrePorProd = new HashMap<>();

        for (Pedido p : validos) {
            for (DetallePedido d : p.getDetalles()) {
                String cod = d.getProducto().getCodigo();
                nombrePorProd.put(cod, d.getProducto().getNombre());
                unidadesPorProd.computeIfAbsent(cod, k -> new long[]{0})[0] += d.getCantidad();
                montoPorProd.put(cod, montoPorProd.getOrDefault(cod, BigDecimal.ZERO).add(d.getSubtotal()));
            }
        }

        List<ProductoVendidoResponse> masVendidos = unidadesPorProd.entrySet().stream()
                .map(e -> new ProductoVendidoResponse(
                        e.getKey(),
                        nombrePorProd.get(e.getKey()),
                        e.getValue()[0],
                        montoPorProd.getOrDefault(e.getKey(), BigDecimal.ZERO)))
                .sorted(Comparator.comparingLong(ProductoVendidoResponse::unidadesVendidas).reversed())
                .limit(10)
                .toList();

        Map<Long, List<Pedido>> porCliente = new LinkedHashMap<>();
        for (Pedido p : validos) {
            porCliente.computeIfAbsent(p.getUsuario().getId(), k -> new ArrayList<>()).add(p);
        }

        List<ClienteResumenResponse> historialClientes = porCliente.values().stream()
                .map(lista -> {
                    Usuario u = lista.get(0).getUsuario();
                    BigDecimal comprado = lista.stream().map(Pedido::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal saldo = lista.stream().filter(Pedido::isPagoPendiente).map(Pedido::getTotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new ClienteResumenResponse(
                            u.getId(),
                            u.getNombre() + " " + u.getApellido(),
                            u.getCorreo(),
                            u.getTipoCliente() != null ? u.getTipoCliente() : "PARTICULAR",
                            lista.size(),
                            comprado,
                            saldo);
                })
                .sorted(Comparator.comparing(ClienteResumenResponse::montoComprado).reversed())
                .toList();

        return new ReportesResponse(validos.size(), ventasTotales, saldoPendienteGlobal, masVendidos, historialClientes);
    }

    private PedidoResponse convertir(Pedido p) {
        List<DetalleResponse> detalles = p.getDetalles().stream()
                .map(d -> new DetalleResponse(d.getProducto().getCodigo(), d.getProducto().getNombre(),
                        d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
                .toList();
        Usuario u = p.getUsuario();
        return new PedidoResponse(
                p.getId(),
                u.getNombre() + " " + u.getApellido(),
                u.getCorreo(),
                u.getTipoCliente() != null ? u.getTipoCliente() : "PARTICULAR",
                p.getEstado().name(),
                p.getModalidadEntrega() != null ? p.getModalidadEntrega() : "RETIRO",
                p.getDireccionEntrega(),
                p.getComunaEntrega(),
                p.getMetodoPago() != null ? p.getMetodoPago() : "CONTADO",
                p.isPagoPendiente(),
                p.getTotal(),
                p.getFechaCreacion(),
                detalles);
    }
}
