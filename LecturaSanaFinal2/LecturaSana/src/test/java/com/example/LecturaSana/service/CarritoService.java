package com.example.LecturaSana.service;

import com.example.LecturaSana.model.CarritoItem;
import com.example.LecturaSana.repository.CarritoItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CarritoService {

    private final CarritoItemRepository carritoItemRepository;

    public CarritoService(CarritoItemRepository carritoItemRepository) {
        this.carritoItemRepository = carritoItemRepository;
    }

    public List<CarritoItem> obtenerCarritoPorSession(String sessionId) {
        return carritoItemRepository.findBySessionId(sessionId);
    }

    public void agregarAlCarrito(String sessionId, Long libroId, String titulo, Double precio, String imagen) {
        CarritoItem itemExistente = carritoItemRepository.findBySessionIdAndLibroId(sessionId, libroId);
        
        if (itemExistente != null) {
            // Si ya existe, incrementar cantidad
            itemExistente.setCantidad(itemExistente.getCantidad() + 1);
            carritoItemRepository.save(itemExistente);
        } else {
            // Si no existe, crear nuevo item
            CarritoItem nuevoItem = new CarritoItem(libroId, titulo, precio, 1, imagen, sessionId);
            carritoItemRepository.save(nuevoItem);
        }
    }

    public void eliminarItemPorId(Long itemId) {
        carritoItemRepository.deleteById(itemId);
    }

    @Transactional
    public void limpiarCarrito(String sessionId) {
        carritoItemRepository.deleteBySessionId(sessionId);
    }

    public double calcularTotal(String sessionId) {
        List<CarritoItem> carrito = obtenerCarritoPorSession(sessionId);
        return carrito.stream()
                .mapToDouble(item -> item.getPrecio() * item.getCantidad())
                .sum();
    }

    public void actualizarItem(CarritoItem item) {
        carritoItemRepository.save(item);
    }
}