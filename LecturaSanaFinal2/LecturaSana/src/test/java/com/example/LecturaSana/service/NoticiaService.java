package com.example.LecturaSana.service;

import com.example.LecturaSana.model.Noticia;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class NoticiaService {

    private List<Noticia> noticias;

    public NoticiaService() {
        ObjectMapper mapper = new ObjectMapper();
        TypeReference<List<Noticia>> typeReference = new TypeReference<>() {
        };
        InputStream inputStream = getClass().getResourceAsStream("/data/noticias.json");
        try {
            noticias = mapper.readValue(inputStream, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo cargar el JSON de noticias", e);
        }
    }

    public List<Noticia> obtenerPorApartado(String apartado) {
        List<Noticia> filtradas = noticias.stream()
                .filter(n -> n.getApartado().equalsIgnoreCase(apartado))
                .collect(Collectors.toList());
        System.out.println("Apartado solicitado: " + apartado + " → " + filtradas.size() + " noticias encontradas");
        return filtradas;
    }

    public Noticia obtenerPorId(Long id) {
        Optional<Noticia> noticia = noticias.stream()
                .filter(n -> n.getId().equals(id))
                .findFirst();
        return noticia.orElse(null);
    }
}
