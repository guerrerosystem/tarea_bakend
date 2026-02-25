package com.ventas.post.api.controller;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Dto.ProductoConNombresDTO;
import com.ventas.post.api.model.Dto.ProductoPostDTO;
import com.ventas.post.api.model.Productos;
import com.ventas.post.api.service.CodigoBarrasService;
import com.ventas.post.api.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/productos")
@CrossOrigin
public class ProductoController {

    @Autowired
    private ProductoService service;
    @Autowired
    private CodigoBarrasService codigoBarrasService;

    @GetMapping
    public List<Productos> listar() {
        return service.listar();

    }

    @GetMapping("/listar")
    public ResponseEntity<List<ProductoConNombresDTO>> listarProductos() {
        List<ProductoConNombresDTO> productos = service.listarProductos();
        return ResponseEntity.ok(productos);
    }
    @GetMapping("/listar_productos_bajos_stock")
    public ResponseEntity<List<ProductoConNombresDTO>> listar_productos_bajos_stock() {
        List<ProductoConNombresDTO> productos = service.listarProductosConStockBajo();
        return ResponseEntity.ok(productos);
    }

@GetMapping("/listar_post")
public ResponseEntity<List<ProductoPostDTO>> listarProductosDTO(
        @RequestParam(required = false) String idCategoria,
        @RequestParam(required = false) String idMarca
) {
    return ResponseEntity.ok(
            service.listarProductosDTO(idCategoria, idMarca)
    );
}



    @GetMapping("/{id}")
    public Map<String, Object> obtenerPorId(@PathVariable String id) {
        return service.obtenerPorId(id)
                .<Map<String, Object>>map(p -> Map.of("success", true, "message", p))
                .orElse(Map.of("success", false, "message", "Producto no encontrado"));
    }
    @DisableOnDemo
    @PostMapping
    public ResponseEntity<Map<String, Object>> registrar(@RequestBody Productos p) {
        Map<String, Object> response = new HashMap<>();
        try {
            Productos producto = service.registrar(p);
            response.put("success", true);
            response.put("message", "Producto registrado correctamente");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable String id, @RequestBody Productos p) {
        Map<String, Object> response = new HashMap<>();

        try {
            p.setId(id); // Asegúrate de establecer el ID desde la URL

            Productos productoActualizado = service.actualizar(p);

            if (productoActualizado == null) {
                response.put("success", false);
                response.put("message", "No tienes permiso para actualizar este producto o no existe.");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            response.put("success", true);
            response.put("message", "Producto actualizado correctamente");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al actualizar el producto: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }


    @DisableOnDemo
    @DeleteMapping("/{id}")
    public Map<String, Object> eliminar(@PathVariable String id) {
        return service.eliminar(id)
                ? Map.of("success", true, "message", "Producto eliminado correctamente")
                : Map.of("success", false, "message", "No se encontró el producto para eliminar");
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<Productos>> buscarPorCodigoONombre(@RequestParam String filtro) {
        List<Productos> productos = service.buscarPorCodigoONombre(filtro);
        return ResponseEntity.ok(productos);
    }




    // ==========================================================
    // 1) GENERAR O ACTUALIZAR POR CÓDIGO DE PRODUCTO
    // ==========================================================
    @PostMapping("/generar/{codigoProducto}")
    public ResponseEntity<Productos> generar(@PathVariable String codigoProducto) {
        Productos p = codigoBarrasService.generarPorCodigoProducto(codigoProducto);
        return ResponseEntity.ok(p);
    }

    // ==========================================================
    // 2) MOSTRAR / LISTAR LA IMAGEN GENERADA
    // ==========================================================
//    @GetMapping("/imagen/{fileName}")
//    public ResponseEntity<byte[]> mostrar(@PathVariable String fileName) {
//        try {
//            byte[] imagen = codigoBarrasService.obtenerCodigoBarras(fileName);
//
//            return ResponseEntity.ok()
//                    .contentType(MediaType.IMAGE_PNG)
//                    .body(imagen);
//
//        } catch (Exception e) {
//            return ResponseEntity.notFound().build();
//        }
//    }
    @GetMapping("/imagen/{codigoProducto}")
    public ResponseEntity<byte[]> mostrar(@PathVariable String codigoProducto) {

        try {
            byte[] imagen = codigoBarrasService.obtenerCodigoBarras(codigoProducto);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(imagen);

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
