
package com.example.LecturaSana.service;

import com.example.LecturaSana.model.TarjetaNovedad;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
public class NovedadService {

    public List<TarjetaNovedad> obtenerNovedades() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = getClass().getResourceAsStream("/data/tarjeta.json"); 
            return mapper.readValue(is, new TypeReference<List<TarjetaNovedad>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Error leyendo tarjeta.json", e);
        }
    }
    
}