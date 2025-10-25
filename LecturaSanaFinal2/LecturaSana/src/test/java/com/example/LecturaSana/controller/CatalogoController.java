package com.example.LecturaSana.controller;

import com.example.LecturaSana.model.Libro;
import com.example.LecturaSana.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@Controller
public class CatalogoController {

    private final LibroService libroService;

    public CatalogoController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping("/catalogo")
    public String catalogo(@RequestParam(value = "categoria", required = false) String categoria,
            @RequestParam(value = "busqueda", required = false) String busqueda,
            Model model) {

        List<Libro> libros;
        String categoriaSeleccionada = "Todas las categorías";
        String terminoBusqueda = "";

        // Lógica de búsqueda
        if (busqueda != null && !busqueda.trim().isEmpty()) {
            libros = libroService.buscarPorTitulo(busqueda);
            terminoBusqueda = busqueda;
            categoriaSeleccionada = "Resultados de búsqueda: '" + busqueda + "'";
        } // Lógica de categoría
        else if (categoria != null && !categoria.isEmpty() && !categoria.equals("all")) {
            libros = libroService.obtenerPorCategoria(categoria);
            categoriaSeleccionada = convertirCategoriaATexto(categoria);
        } // Todos los libros
        else {
            libros = libroService.obtenerTodos();
        }

        List<String> categorias = libroService.obtenerTodasLasCategorias();
        Map<String, Integer> conteosPorCategoria = libroService.obtenerConteosPorCategoria();
        Map<String, String> coloresCategorias = crearMapaColoresCategorias();

        model.addAttribute("libros", libros);
        model.addAttribute("categorias", categorias);
        model.addAttribute("coloresCategorias", coloresCategorias);
        model.addAttribute("conteosPorCategoria", conteosPorCategoria);
        model.addAttribute("categoriaSeleccionada", categoriaSeleccionada);
        model.addAttribute("totalLibros", libroService.obtenerTotalLibros());
        model.addAttribute("terminoBusqueda", terminoBusqueda);

        return "catalogo";
    }

    // ===== ADMINISTRACIÓN DE LIBROS =====
    @GetMapping("/admin/libros")
    public String listarLibrosAdmin(Model model) {
        model.addAttribute("libros", libroService.obtenerTodos());
        return "admin/libros";
    }

    @GetMapping("/admin/libros/nuevo")
    public String mostrarFormularioNuevoLibro(Model model) {
        model.addAttribute("libro", new Libro());
        model.addAttribute("categorias", obtenerCategoriasPredefinidas());
        return "admin/form-libro";
    }

    @PostMapping("/admin/libros/guardar")
    public String guardarLibro(@Valid @ModelAttribute Libro libro,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categorias", obtenerCategoriasPredefinidas());
            return "admin/form-libro";
        }

        libroService.guardarLibro(libro);
        return "redirect:/admin/libros";
    }

    @GetMapping("/admin/libros/editar/{id}")
    public String mostrarFormularioEditarLibro(@PathVariable Long id, Model model) {
        Optional<Libro> libro = libroService.obtenerPorId(id);
        if (libro.isPresent()) {
            model.addAttribute("libro", libro.get());
            model.addAttribute("categorias", obtenerCategoriasPredefinidas());
            return "admin/form-libro";
        }
        return "redirect:/admin/libros";
    }

    @GetMapping("/admin/libros/eliminar/{id}")
    public String eliminarLibro(@PathVariable Long id) {
        libroService.eliminarLibro(id);
        return "redirect:/admin/libros";
    }

    // ===== MÉTODOS PRIVADOS DE UTILIDAD =====
    private Map<String, String> crearMapaColoresCategorias() {
        Map<String, String> coloresCategorias = new HashMap<>();
        coloresCategorias.put("accion", "danger");
        coloresCategorias.put("drama", "primary");
        coloresCategorias.put("romance", "success");
        coloresCategorias.put("ciencia-ficcion", "info");
        coloresCategorias.put("fantasia", "warning");
        coloresCategorias.put("terror", "dark");
        coloresCategorias.put("biografia", "secondary");
        coloresCategorias.put("manga", "success");
        coloresCategorias.put("comic", "warning");
        return coloresCategorias;
    }

    private String convertirCategoriaATexto(String categoria) {
        return switch (categoria.toLowerCase()) {
            case "accion" ->
                "Acción y Aventura";
            case "drama" ->
                "Drama";
            case "romance" ->
                "Romance";
            case "ciencia-ficcion" ->
                "Ciencia Ficción";
            case "fantasia" ->
                "Fantasía";
            case "terror" ->
                "Terror";
            case "biografia" ->
                "Biografía";
            case "manga" ->
                "Manga";
            case "comic" ->
                "Cómic";
            default ->
                categoria.substring(0, 1).toUpperCase() + categoria.substring(1);
        };
    }

    private List<String> obtenerCategoriasPredefinidas() {
        return List.of("accion", "drama", "romance", "ciencia-ficcion",
                "fantasia", "terror", "biografia", "manga", "comic");
    }
}
