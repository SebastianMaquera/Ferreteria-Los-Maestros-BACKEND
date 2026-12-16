package cl.duoc.backendMaestro.pedidos.model;

import cl.duoc.backendMaestro.usuarios.model.Usuario;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado = EstadoPedido.CONFIRMADO;

    @Column(name = "modalidad_entrega", length = 20)
    private String modalidadEntrega = "RETIRO";

    @Column(name = "direccion_entrega", length = 250)
    private String direccionEntrega;

    @Column(name = "comuna_entrega", length = 80)
    private String comunaEntrega;

    @Column(name = "metodo_pago", length = 30)
    private String metodoPago = "CONTADO";

    @Column(name = "pago_pendiente", nullable = false)
    private boolean pagoPendiente = false;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    protected Pedido() {}

    public Pedido(Usuario usuario) {
        this.usuario = usuario;
        this.total = BigDecimal.ZERO;
    }

    public void agregarDetalle(DetallePedido detalle) {
        detalles.add(detalle);
        detalle.setPedido(this);
        total = total.add(detalle.getSubtotal());
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public BigDecimal getTotal() { return total; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public String getModalidadEntrega() { return modalidadEntrega; }
    public void setModalidadEntrega(String modalidadEntrega) { this.modalidadEntrega = modalidadEntrega; }
    public String getDireccionEntrega() { return direccionEntrega; }
    public void setDireccionEntrega(String direccionEntrega) { this.direccionEntrega = direccionEntrega; }
    public String getComunaEntrega() { return comunaEntrega; }
    public void setComunaEntrega(String comunaEntrega) { this.comunaEntrega = comunaEntrega; }
    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
    public boolean isPagoPendiente() { return pagoPendiente; }
    public void setPagoPendiente(boolean pagoPendiente) { this.pagoPendiente = pagoPendiente; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public List<DetallePedido> getDetalles() { return detalles; }
}
