package com.ventas.post.api.controller;

import com.ventas.post.api.annotation.DisableOnDemo;
import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Dto.ClienteBusquedaDTO;
import com.ventas.post.api.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/clientes")
public class ClienteController {
    @Autowired
    private ClienteService clienteService;
    @DisableOnDemo
    @PostMapping
    public ResponseEntity<Cliente> registrarCliente(@RequestBody Cliente cliente) {
        return ResponseEntity.ok(clienteService.registrarCliente(cliente));
    }

    @GetMapping
    public ResponseEntity<List<Cliente>> listarClientes() {
        return ResponseEntity.ok(clienteService.listarClientes());
    }

//    @GetMapping("/buscar")
//    public ResponseEntity<List<ClienteBusquedaDTO>> buscarClientes(
//            @RequestParam String q
//    ) {
//        return ResponseEntity.ok(
//                clienteService.buscarClientes(q)
//        );
//    }
@GetMapping("/buscar")
public List<ClienteBusquedaDTO> buscarClientes(
        @RequestParam("filtro") String filtro
) {
    return clienteService.buscarClientes(filtro);
}

    @GetMapping("/{id}")
    public ResponseEntity<Cliente> obtenerCliente(@PathVariable String id) {
        return ResponseEntity.ok(clienteService.obtenerPorId(id));
    }

    @DisableOnDemo
    @PutMapping("/{id}")
    public ResponseEntity<Cliente> actualizarCliente(@PathVariable String id, @RequestBody Cliente cliente) {
        return ResponseEntity.ok(clienteService.actualizarCliente(id, cliente));
    }
    @DisableOnDemo
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminarCliente(@PathVariable String id) {
        clienteService.eliminarCliente(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cliente eliminado correctamente");

        return ResponseEntity.ok(response);
    }

}
