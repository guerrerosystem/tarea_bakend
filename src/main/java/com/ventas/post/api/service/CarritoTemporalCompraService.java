package com.ventas.post.api.service;

import com.ventas.post.api.model.CarritoTemporalCompra;

import com.ventas.post.api.model.Dto.CarritoCompraDTO;
import com.ventas.post.api.model.Productos;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.repository.CarritoTemporalCompraRepository;
import com.ventas.post.api.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarritoTemporalCompraService {

    @Autowired
    private CarritoTemporalCompraRepository repository;
    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ProductoRepository productoRepository;


    public CarritoTemporalCompra agregarItem(CarritoTemporalCompra nuevoItem) {
        Usuarios usuarioAutenticado = usuarioService.obtenerPersonalAutenticado();
        nuevoItem.setIdUsuario(usuarioAutenticado.getId());

        productoRepository.findById(nuevoItem.getIdProducto())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        Optional<CarritoTemporalCompra> existente = repository.findByIdUsuarioAndIdProducto(
                nuevoItem.getIdUsuario(), nuevoItem.getIdProducto());

        if (existente.isPresent()) {
            CarritoTemporalCompra itemExistente = existente.get();
            BigDecimal cantidadTotal = itemExistente.getCantidad().add(nuevoItem.getCantidad());
            itemExistente.setCantidad(cantidadTotal);
            return repository.save(itemExistente);
        } else {
            return repository.save(nuevoItem);
        }
    }


    public List<CarritoCompraDTO> listarItemsPorUsuarioDTO() {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        List<CarritoTemporalCompra> items = repository.findByIdUsuario(usuario.getId());

        return items.stream().map(item -> {
            Productos producto = productoRepository.findById(item.getIdProducto()).orElse(null);
            return new CarritoCompraDTO(
                    item.getId(),
                    item.getIdProducto(),
                    producto != null ? producto.getNombre() : "No encontrado",
                    producto != null ? producto.getCodigo() : "No encontrado",
                    item.getCantidad(),
                    item.getPrecioUnitario(),
                    item.getFechaAgregado()
            );
        }).collect(Collectors.toList());
    }

    public void eliminarItem(String id) {
        repository.deleteById(id);
    }

    @Transactional
    public void cancelarCompra() {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        List<CarritoTemporalCompra> items = repository.findByIdUsuario(usuario.getId());

        if (!items.isEmpty()) {
            repository.deleteAll(items);
        }
    }

    @Transactional
    public CarritoTemporalCompra actualizarCantidad(String idCarrito, BigDecimal nuevaCantidad) {
        CarritoTemporalCompra item = repository.findById(idCarrito)
                .orElseThrow(() -> new RuntimeException("Item no encontrado en el carrito"));

        // Como es compra, no validamos stock
        item.setCantidad(nuevaCantidad);
        repository.save(item);
        return item;
    }



}
