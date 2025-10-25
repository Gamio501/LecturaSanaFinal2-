package com.example.LecturaSana.controller;

import com.example.LecturaSana.model.Noticia;
import com.example.LecturaSana.model.TarjetaNovedad;
import com.example.LecturaSana.service.NoticiaService;
import com.example.LecturaSana.service.NovedadService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class NovedadesController {

    private final NovedadService novedadService;
    private final NoticiaService noticiaService;

    public NovedadesController(NovedadService novedadService, NoticiaService noticiaService) {
        this.novedadService = novedadService;
        this.noticiaService = noticiaService;

    }

    @GetMapping("/novedades")
    public String novedades(Model model) {
        List<TarjetaNovedad> novedades = novedadService.obtenerNovedades();
        model.addAttribute("novedades", novedades);
        return "novedades";
    }

    @GetMapping("/detalle/{apartado}")
    public String detallePorApartado(@PathVariable String apartado, Model model) {
        List<Noticia> noticias = noticiaService.obtenerPorApartado(apartado);
        model.addAttribute("noticias", noticias);
        model.addAttribute("apartado", apartado);
        return "noticias";
    }
}
