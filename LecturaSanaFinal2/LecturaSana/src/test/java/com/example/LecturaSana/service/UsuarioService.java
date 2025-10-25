package com.example.LecturaSana.service;

import com.example.LecturaSana.model.Usuario;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private static final String FILE_PATH = "dato/usuarios.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Leer lista de usuarios desde JSON
    public List<Usuario> leerUsuarios() {
        try {
            File file = new File(FILE_PATH);
            if (!file.exists()) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(file, new TypeReference<List<Usuario>>() {});
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // Guardar lista de usuarios en JSON
    public void guardarUsuarios(List<Usuario> usuarios) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValue(new File(FILE_PATH), usuarios);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Registrar un nuevo usuario (validando email único)
    public boolean registrarUsuario(Usuario usuario) {
        List<Usuario> usuarios = leerUsuarios();

        // Validar email duplicado
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(usuario.getEmail())) {
                return false; // correo ya existe
            }
        }

        usuarios.add(usuario);
        guardarUsuarios(usuarios);
        return true;
    }

    // Validar login
    public Usuario validarLogin(String email, String password) {
        List<Usuario> usuarios = leerUsuarios();

        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email)
                    && u.getPassword().equals(password)) {
                return u; // login correcto
            }
        }
        return null; // login inválido
    }
}
