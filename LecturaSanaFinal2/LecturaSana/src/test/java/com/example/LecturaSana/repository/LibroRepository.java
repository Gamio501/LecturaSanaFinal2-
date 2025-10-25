package com.example.LecturaSana.repository;

import com.example.LecturaSana.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Consultas derivadas
    List<Libro> findByCategoria(String categoria);

    List<Libro> findByNovedadTrue();

    List<Libro> findByTituloContainingIgnoreCase(String titulo);

    List<Libro> findByAutorContainingIgnoreCase(String autor);

    List<Libro> findByCategoriaContainingIgnoreCase(String categoria);

    // Consultas personalizadas
    @Query("SELECT DISTINCT l.categoria FROM Libro l WHERE l.categoria IS NOT NULL ORDER BY l.categoria")
    List<String> findDistinctCategorias();

    @Query("SELECT l.categoria, COUNT(l) FROM Libro l WHERE l.categoria IS NOT NULL GROUP BY l.categoria ORDER BY l.categoria")
    List<Object[]> countLibrosPorCategoria();

    @Query("SELECT COUNT(l) FROM Libro l WHERE l.novedad = true")
    Long countNovedades();

    @Query("SELECT AVG(l.precio) FROM Libro l")
    Double findPrecioPromedio();

    @Query("SELECT l FROM Libro l WHERE l.stock < :stockMinimo")
    List<Libro> findLibrosStockBajo(@Param("stockMinimo") Integer stockMinimo);

    @Query("SELECT MAX(l.id) FROM Libro l")
    Long findMaxId();

    // Búsqueda en múltiples campos
    @Query("SELECT l FROM Libro l WHERE "
            + "LOWER(l.titulo) LIKE LOWER(CONCAT('%', :termino, '%')) OR "
            + "LOWER(l.autor) LIKE LOWER(CONCAT('%', :termino, '%')) OR "
            + "LOWER(l.categoria) LIKE LOWER(CONCAT('%', :termino, '%'))")
    List<Libro> buscarEnTodosLosCampos(@Param("termino") String termino);
}
