package cl.duoc.backendMaestro.catalogo.repository;

import cl.duoc.backendMaestro.catalogo.model.Categoria;
import cl.duoc.backendMaestro.catalogo.model.Subcategoria;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubcategoriaRepository extends JpaRepository<Subcategoria,Long> {
    Optional<Subcategoria> findByNombreIgnoreCaseAndCategoria(String nombre, Categoria categoria);
}
