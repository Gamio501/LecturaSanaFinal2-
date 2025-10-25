package com.example.LecturaSana.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.LecturaSana.model.Usuario;
import com.example.LecturaSana.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class RegistroController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

  @PostMapping("/procesar_registro")
public String procesarRegistro(@ModelAttribute Usuario usuario, HttpSession session) {

    // Guardar en sesión
    session.setAttribute("usuarioNombre", usuario.getNombre());
    session.setAttribute("usuarioEmail", usuario.getEmail());

    // Guardar en JSON con validación
    if (usuarioService.registrarUsuario(usuario)) {
        return "redirect:/perfil"; // si se registró bien
    } else {
        // Si el correo ya existe, vuelve al registro con error
        session.setAttribute("errorRegistro", "El correo ya está registrado");
        return "redirect:/registro";
    }
}
}