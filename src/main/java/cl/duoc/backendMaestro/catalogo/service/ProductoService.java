package cl.duoc.backendMaestro.catalogo.service;

import cl.duoc.backendMaestro.catalogo.dto.ProductoRequestDTO;
import cl.duoc.backendMaestro.catalogo.dto.ProductoResponseDTO;
import cl.duoc.backendMaestro.catalogo.model.Categoria;
import cl.duoc.backendMaestro.catalogo.model.Producto;
import cl.duoc.backendMaestro.catalogo.model.Subcategoria;
import cl.duoc.backendMaestro.catalogo.repository.CategoriaRepository;
import cl.duoc.backendMaestro.catalogo.repository.ProductoRepository;
import cl.duoc.backendMaestro.catalogo.repository.SubcategoriaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
public class ProductoService {
    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final SubcategoriaRepository subcategoriaRepository;

    public ProductoService(ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            SubcategoriaRepository subcategoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.subcategoriaRepository = subcategoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listarProductos() {
        return productoRepository.findAll().stream().map(ProductoResponseDTO::desde).toList(
    );
    }
    @Transactional(readOnly = true)
    public Optional<ProductoResponseDTO> buscarPorCodigo(String codigo) {
        return productoRepository.findById(codigo).map(ProductoResponseDTO::desde);
    }
    @Transactional
    public ProductoResponseDTO crear(ProductoRequestDTO req) {
        String codigo = (req.codigo() == null || req.codigo().isBlank())
        ? generarCodigo() : req.codigo().trim().toUpperCase();
        if (productoRepository.existsById(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un producto con el código " + codigo + ".");
        }
        Producto producto = new Producto(codigo);
        aplicarDatos(producto, req);
        return ProductoResponseDTO.desde(productoRepository.save(producto));
    }
    @Transactional
    public ProductoResponseDTO actualizar(String codigo, ProductoRequestDTO req) {
        Producto producto = productoRepository.findById(codigo)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe."));
        aplicarDatos(producto, req);
        return ProductoResponseDTO.desde(productoRepository.save(producto));
    }
    @Transactional
    public void eliminar(String codigo) {
        if (!productoRepository.existsById(codigo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El producto no existe.");
        }
        try {
            productoRepository.deleteById(codigo);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
            "No se puede eliminar: el producto ya aparece en pedidos.");
        }
    }
    private void aplicarDatos(Producto p, ProductoRequestDTO req) {
        p.setNombre(req.nombre().trim());
        p.setSubcategoria(obtenerSubcategoria(req.categoria(), req.subcategoria()));
        p.setMarca(req.marca());
        p.setUnidad(req.unidad());
        p.setPrecioVenta(req.precioVenta());
        p.setPrecioCompra(req.precioCompra() != null ? req.precioCompra() : req.precioVenta());
        p.setStock(req.stock());
        p.setStockMinimo(req.stockMinimo() != null ? req.stockMinimo() : 5);
        p.setDestacado(req.destacado());
        p.setImagen(req.imagen());
    }

    private Subcategoria obtenerSubcategoria(String nombreCategoria, String nombreSub) {
        String sub = (nombreSub == null || nombreSub.isBlank()) ? "General" : nombreSub.trim();
        Categoria categoria =
        categoriaRepository.findByNombreIgnoreCase(nombreCategoria.trim())
        .orElseGet(() -> categoriaRepository.save(new
        Categoria(nombreCategoria.trim())));
        return subcategoriaRepository.findByNombreIgnoreCaseAndCategoria(sub,
        categoria)
        .orElseGet(() -> subcategoriaRepository.save(new
        Subcategoria(sub, categoria)));
    }
    private String generarCodigo() {
        long n = productoRepository.count() + 1;
        String codigo;
        do {
            codigo = String.format("PR%03d", n++);
        } while (productoRepository.existsById(codigo));
        return codigo;
    }
}
