package com.example.LecturaSana.service;

import com.example.LecturaSana.model.Libro;
import com.example.LecturaSana.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.HashMap;
import java.util.logging.Logger;

@Service
@Transactional
public class LibroService {

    private static final Logger logger = Logger.getLogger(LibroService.class.getName());
    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    // CRUD básico
    public List<Libro> obtenerTodos() {
        logger.info("Obteniendo todos los libros...");
        return libroRepository.findAll();
    }

    public Optional<Libro> obtenerPorId(Long id) {
        return libroRepository.findById(id);
    }

    public Libro guardarLibro(Libro libro) {
        // Si el libro no tiene ID (es nuevo), asignar uno automáticamente
        if (libro.getId() == null) {
            // Encontrar el máximo ID existente y sumar 1
            Long maxId = libroRepository.findMaxId();
            libro.setId(maxId != null ? maxId + 1 : 1L);
        }
        return libroRepository.save(libro);
    }

    public void eliminarLibro(Long id) {
        libroRepository.deleteById(id);
    }

    // Consultas específicas
    public List<Libro> obtenerPorCategoria(String categoria) {
        if (categoria == null || categoria.isEmpty() || categoria.equals("all")) {
            return obtenerTodos();
        }
        return libroRepository.findByCategoria(categoria);
    }

    public List<Libro> obtenerNovedades() {
        return libroRepository.findByNovedadTrue();
    }

    public List<Libro> buscarPorTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return obtenerTodos();
        }
        return libroRepository.findByTituloContainingIgnoreCase(titulo);
    }

    // Nueva función de búsqueda mejorada
    public List<Libro> buscarLibros(String termino) {
        if (termino == null || termino.trim().isEmpty()) {
            return obtenerTodos();
        }
        return libroRepository.buscarEnTodosLosCampos(termino);
    }

    public List<Libro> obtenerLibrosStockBajo() {
        return libroRepository.findLibrosStockBajo(10);
    }

    // Métodos para estadísticas
    public List<String> obtenerTodasLasCategorias() {
        return libroRepository.findDistinctCategorias();
    }

    public int obtenerTotalLibros() {
        return (int) libroRepository.count();
    }

    public Long obtenerTotalNovedades() {
        Long count = libroRepository.countNovedades();
        return count != null ? count : 0L;
    }

    public Map<String, Integer> obtenerConteosPorCategoria() {
        List<Object[]> resultados = libroRepository.countLibrosPorCategoria();
        Map<String, Integer> conteos = new HashMap<>();

        for (Object[] resultado : resultados) {
            String categoria = (String) resultado[0];
            Long count = (Long) resultado[1];
            conteos.put(categoria, count.intValue());
        }

        return conteos;
    }

    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();
        estadisticas.put("totalLibros", libroRepository.count());
        estadisticas.put("totalNovedades", obtenerTotalNovedades());

        Double precioPromedio = libroRepository.findPrecioPromedio();
        estadisticas.put("precioPromedio", precioPromedio != null ? precioPromedio : 0.0);

        estadisticas.put("librosStockBajo", libroRepository.findLibrosStockBajo(10).size());

        return estadisticas;
    }
}
