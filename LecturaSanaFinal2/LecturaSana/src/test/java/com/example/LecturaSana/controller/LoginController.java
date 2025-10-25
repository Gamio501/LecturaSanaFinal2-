package com.example.LecturaSana.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.LecturaSana.model.Usuario;
import com.example.LecturaSana.service.UsuarioService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/procesar_login")
    public String procesarLogin(@RequestParam String email,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {

        Usuario usuario = usuarioService.validarLogin(email, password);

        if (usuario == null) {
            model.addAttribute("errorLogin", "Usuario o contraseña incorrectos");
            return "login";
        }

        session.setAttribute("usuarioNombre", usuario.getNombre());
        session.setAttribute("usuarioEmail", usuario.getEmail());
        return "redirect:/perfil";
    }

    @GetMapping("/perfil")
    public String perfil(HttpSession session, Model model) {
        String usuario = (String) session.getAttribute("usuarioNombre");
        if (usuario == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuarioNombre", usuario);
        return "perfil";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
