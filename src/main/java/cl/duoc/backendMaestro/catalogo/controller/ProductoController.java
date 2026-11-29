package cl.duoc.backendMaestro.catalogo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.backendMaestro.catalogo.dto.ProductoRequestDTO;
import cl.duoc.backendMaestro.catalogo.dto.ProductoResponseDTO;
import cl.duoc.backendMaestro.catalogo.service.ProductoService;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private final ProductoService productoService;
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoResponseDTO> listarProductos() {
        return productoService.listarProductos();
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<ProductoResponseDTO> buscarPorCodigo(
        @PathVariable String codigo
    ) {
        return productoService.buscarPorCodigo(codigo)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody
    ProductoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{codigo}")
    public ProductoResponseDTO actualizar(@PathVariable String codigo, @Valid @RequestBody ProductoRequestDTO request) {
        return productoService.actualizar(codigo, request);
    }
    
    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> eliminar(@PathVariable String codigo) {
        productoService.eliminar(codigo);
        return ResponseEntity.noContent().build();
    }
}
