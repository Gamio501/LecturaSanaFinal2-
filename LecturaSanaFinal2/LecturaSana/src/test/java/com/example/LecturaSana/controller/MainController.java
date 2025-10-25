package com.example.LecturaSana.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.LecturaSana.model.Libro;
import com.example.LecturaSana.service.LibroService;

@Controller
public class MainController {

    private final LibroService libroService;

    public MainController(LibroService libroService) {
        this.libroService = libroService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Libro> novedades = libroService.obtenerNovedades();
        List<Libro> recomendaciones = libroService.obtenerTodos()
                .stream()
                .limit(3)
                .collect(Collectors.toList());

        model.addAttribute("novedades", novedades);
        model.addAttribute("recomendaciones", recomendaciones);
        return "index";
    }
}
