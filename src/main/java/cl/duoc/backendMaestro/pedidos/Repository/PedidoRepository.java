package cl.duoc.backendMaestro.pedidos.repository;

import cl.duoc.backendMaestro.pedidos.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioIdOrderByFechaCreacionDesc(Long idUsuario);
}