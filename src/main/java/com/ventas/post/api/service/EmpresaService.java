package com.ventas.post.api.service;


import com.ventas.post.api.model.Dto.EmpresaDTO;
import com.ventas.post.api.model.Empresa;
import com.ventas.post.api.repository.EmpresaRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class EmpresaService {
    @Autowired
    private  EmpresaRepository empresaRepository;

    public List<Empresa> listar() {
        return empresaRepository.findAll();
    }

    public Empresa obtenerPorId(String id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada con ID: " + id));
    }
    public Empresa buscarPorId(String id) {
        return empresaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));
    }

    public Empresa registrar(Empresa empresa) {
        empresa.setFechaRegistro(LocalDateTime.now());
//        empresa.setRuc("99999999999");
//        empresa.setEmail("1@gmail.com");
        return empresaRepository.save(empresa);
    }

    public Empresa actualizar(String id, Empresa empresaActualizada) {
        Empresa empresa = obtenerPorId(id);
        empresa.setNombreComercial(empresaActualizada.getNombreComercial());
        empresa.setRuc(empresaActualizada.getRuc());
        empresa.setDireccion(empresaActualizada.getDireccion());
        empresa.setTelefono(empresaActualizada.getTelefono());
        empresa.setEmail(empresaActualizada.getEmail());
        return empresaRepository.save(empresa);
    }

    public void eliminar(String id) {
        empresaRepository.deleteById(id);
    }
//    public List<EmpresaDTO> listarEmpresas() {
//        return empresaRepository.findAll()
//                .stream()
//                .map(emp -> new EmpresaDTO(
//                        emp.getIdpadre(),
//                        emp.getNombreComercial(),
//                        emp.getRazonSocial(),
//                        emp.getIdEmpresa(),
//                        emp.getLlaves()
//                ))
//                .collect(Collectors.toList());
//    }
public List<EmpresaDTO> listarEmpresas() {
    return empresaRepository.findAll()
            .stream()
            .map(emp -> new EmpresaDTO(
                    emp.getIdEmpresa(),
                    emp.getRuc(),
                    emp.getRazonSocial(),
                    emp.getNombreComercial(),
                    emp.getDireccion(),
                    emp.getTelefono(),
                    emp.getEmail(),
                    emp.getRepresentanteLegal(),
                    emp.getEstado(),
                    emp.getLlaves(),
                    emp.getIdpadre()
            ))
            .collect(Collectors.toList());
}
    public String obtenerNombrePorId(String idEmpresa) {
        if (idEmpresa == null || idEmpresa.isBlank()) {
            return null;
        }

        return empresaRepository.findById(idEmpresa)
                .map(Empresa::getNombreComercial)
                .orElse(null);
    }
}
