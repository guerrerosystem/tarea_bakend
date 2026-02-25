package com.ventas.post.api.service;


import com.ventas.post.api.model.Cliente;
import com.ventas.post.api.model.Dto.ClienteBusquedaDTO;
import com.ventas.post.api.model.Usuarios;
import com.ventas.post.api.model.Venta;
import com.ventas.post.api.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired UsuarioService usuarioService;


    public Cliente registrarCliente(Cliente cliente) {
        // Obtener el usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();


        // Asignar la empresa del usuario al cliente
        cliente.setIdEmpresa(usuario.getIdEmpresa());
        cliente.setIdPadre(usuario.getIdPadre());

        return clienteRepository.save(cliente);
    }

    public List<Cliente> listarClientes() {
        // Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        // Retornar solo los clientes de su empresa
        return clienteRepository.findByIdEmpresa(idEmpresa);
    }




//    public Cliente obtenerPorId(String id) {
//        return clienteRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + id));
//    }

    public Cliente actualizarCliente(String id, Cliente clienteActualizado) {
        Cliente clienteExistente = obtenerPorId(id);

        clienteExistente.setNombres(clienteActualizado.getNombres());
        clienteExistente.setApellidos(clienteActualizado.getApellidos());
        clienteExistente.setDni(clienteActualizado.getDni());
        clienteExistente.setRuc(clienteActualizado.getRuc());
        clienteExistente.setDireccion(clienteActualizado.getDireccion());
        clienteExistente.setCorreo(clienteActualizado.getCorreo());
        clienteExistente.setTelefono(clienteActualizado.getTelefono());
        clienteExistente.setTipoCliente(clienteActualizado.getTipoCliente());
        clienteExistente.setActivo(clienteActualizado.getActivo());

        return clienteRepository.save(clienteExistente);
    }

    public void eliminarCliente(String id) {
        clienteRepository.deleteById(id);
    }


    public List<ClienteBusquedaDTO> buscarClientes(String filtro) {

        if (filtro == null || filtro.trim().length() < 2) {
            return List.of();
        }

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        PageRequest page = PageRequest.of(0, 10);

        return clienteRepository
                .buscarPorEmpresa(idEmpresa, filtro.trim(), page)
                .map(c -> new ClienteBusquedaDTO(
                        c.getId(),
                        c.getNombres(),
                        c.getApellidos(),
                        c.getDni(),
                        c.getRuc()
                ))
                .getContent();
    }
    public Cliente obtenerPorId(String id) {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresa = usuario.getIdEmpresa();

        return clienteRepository.findByIdAndIdEmpresa(id, idEmpresa)
                .orElseThrow(() ->
                        new RuntimeException("Cliente no encontrado o no pertenece a la empresa")
                );
    }

}
