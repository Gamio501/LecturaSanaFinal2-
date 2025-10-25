package com.example.LecturaSana.controller;

import com.example.LecturaSana.model.CarritoItem;
import com.example.LecturaSana.model.Pedido;
import com.example.LecturaSana.service.CarritoService;
import com.example.LecturaSana.service.PedidoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class CarritoController {

    private final CarritoService carritoService;
    private final PedidoService pedidoService;

    public CarritoController(CarritoService carritoService, PedidoService pedidoService) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/carrito")
    public String carrito(HttpSession session, Model model) {
        String sessionId = session.getId();
        List<CarritoItem> carrito = carritoService.obtenerCarritoPorSession(sessionId);
        model.addAttribute("carrito", carrito);
        
        // Calcular total
        double total = carritoService.calcularTotal(sessionId);
        model.addAttribute("total", total);
        
        return "carrito";
    }

    @PostMapping("/carrito/agregar")
    public String agregarAlCarrito(@RequestParam Long libroId,
                                  @RequestParam String titulo,
                                  @RequestParam Double precio,
                                  @RequestParam String imagen,
                                  HttpSession session) {
        
        String sessionId = session.getId();
        carritoService.agregarAlCarrito(sessionId, libroId, titulo, precio, imagen);
        
        return "redirect:/catalogo?agregado=true";
    }

    @PostMapping("/carrito/eliminar/{id}")
    public String eliminarDelCarrito(@PathVariable Long id, HttpSession session) {
        carritoService.eliminarItemPorId(id);
        return "redirect:/carrito";
    }

    @PostMapping("/carrito/actualizar-cantidad")
    public String actualizarCantidad(@RequestParam Long itemId,
                                    @RequestParam Integer cantidad,
                                    HttpSession session) {
        
        String sessionId = session.getId();
        
        if (cantidad <= 0) {
            // Si la cantidad es 0 o negativa, eliminar el item
            carritoService.eliminarItemPorId(itemId);
        } else {
            // Buscar el item y actualizar su cantidad
            List<CarritoItem> carrito = carritoService.obtenerCarritoPorSession(sessionId);
            Optional<CarritoItem> itemOptional = carrito.stream()
                    .filter(item -> item.getId().equals(itemId))
                    .findFirst();
            
            if (itemOptional.isPresent()) {
                CarritoItem item = itemOptional.get();
                item.setCantidad(cantidad);
                carritoService.actualizarItem(item);
            }
        }
        return "redirect:/carrito";
    }

    @PostMapping("/carrito/procesar")
    public String procesarPedido(HttpSession session, Model model) {
        String sessionId = session.getId();
        List<CarritoItem> carrito = carritoService.obtenerCarritoPorSession(sessionId);

        System.out.println("Procesando pedido. Carrito: " + (carrito != null ? carrito.size() + " items" : "vacío"));

        if (carrito != null && !carrito.isEmpty()) {
            double total = carritoService.calcularTotal(sessionId);

            // Crear una COPIA de los items para el pedido
            List<CarritoItem> itemsParaPedido = new ArrayList<>();
            for (CarritoItem item : carrito) {
                CarritoItem itemCopia = new CarritoItem();
                itemCopia.setLibroId(item.getLibroId());
                itemCopia.setTitulo(item.getTitulo());
                itemCopia.setPrecio(item.getPrecio());
                itemCopia.setCantidad(item.getCantidad());
                itemCopia.setImagen(item.getImagen());
                itemCopia.setSessionId("PEDIDO_" + sessionId + "_" + System.currentTimeMillis());
                itemsParaPedido.add(itemCopia);
            }

            // Crear nuevo pedido con la COPIA de los items
            Pedido pedido = new Pedido(
                    LocalDateTime.now(),
                    total,
                    sessionId,
                    itemsParaPedido
            );

            System.out.println("Guardando pedido. Total: " + total);
            pedidoService.guardarPedido(pedido);
            
            // LIMPIAR EL CARRITO ORIGINAL
            carritoService.limpiarCarrito(sessionId);
            
            model.addAttribute("mensaje", "Pedido procesado con éxito. Número de pedido: " + pedido.getId());
            
            // Forzar recarga del carrito vacío
            model.addAttribute("carrito", new ArrayList<CarritoItem>());
            model.addAttribute("total", 0.0);
            
        } else {
            model.addAttribute("mensaje", "El carrito está vacío.");
            model.addAttribute("carrito", new ArrayList<CarritoItem>());
            model.addAttribute("total", 0.0);
        }
        
        return "carrito";
    }

    @PostMapping("/carrito/limpiar")
    public String limpiarCarrito(HttpSession session) {
        String sessionId = session.getId();
        carritoService.limpiarCarrito(sessionId);
        return "redirect:/carrito";
    }
}