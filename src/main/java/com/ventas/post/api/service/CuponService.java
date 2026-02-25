package com.ventas.post.api.service;



import com.ventas.post.api.model.Cupon;
import com.ventas.post.api.model.Dto.CuponDTO;
import com.ventas.post.api.model.Empresa;
import com.ventas.post.api.model.emuns.TipoDescuento;
import com.ventas.post.api.repository.CuponRepository;
import com.ventas.post.api.repository.EmpresaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
@Service
@RequiredArgsConstructor
public class CuponService {

    private final CuponRepository cuponRepo;
    private final EmpresaRepository empresaRepo;

    // Listar cupones por empresa
    public List<CuponDTO> listarPorEmpresa(String empresaId) {
        return cuponRepo.findByEmpresaIdEmpresa(empresaId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // Obtener cupón por id validando empresa
    public CuponDTO obtenerPorId(String id, String empresaId) {
        Cupon cupon = cuponRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cupón no encontrado"));

        if (!cupon.getEmpresa().getIdEmpresa().equals(empresaId)) {
            throw new RuntimeException("Acceso denegado");
        }

        return toDTO(cupon);
    }

    // Crear cupón
    public CuponDTO crear(CuponDTO dto) {

        Empresa empresa = empresaRepo.findById(dto.getEmpresaId())
                .orElseThrow(() -> new RuntimeException("Empresa no encontrada"));

        if (dto.getTipo() == TipoDescuento.PORCENTAJE &&
                dto.getDescuento().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new RuntimeException("El porcentaje no puede ser mayor a 100%");
        }

        if (dto.getMaxUsos() == null || dto.getMaxUsos() <= 0) {
            throw new RuntimeException("Debe tener un máximo de usos válido");
        }

        Cupon cupon = new Cupon();
        cupon.setCodigo(dto.getCodigo());
        cupon.setDescuento(dto.getDescuento());
        cupon.setTipo(dto.getTipo());
        cupon.setActivo(dto.getActivo());
        cupon.setVencimiento(dto.getVencimiento());
        cupon.setMaxUsos(dto.getMaxUsos());
        cupon.setUsosActuales(0);
        cupon.setEmpresa(empresa);

        return toDTO(cuponRepo.save(cupon));
    }

    // Actualizar cupón
    public CuponDTO actualizar(String id, CuponDTO dto) {

        Cupon cupon = cuponRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cupón no encontrado"));

        if (!cupon.getEmpresa().getIdEmpresa().equals(dto.getEmpresaId())) {
            throw new RuntimeException("No pertenece a esta empresa");
        }

        if (dto.getTipo() == TipoDescuento.PORCENTAJE &&
                dto.getDescuento().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new RuntimeException("El porcentaje no puede ser mayor a 100%");
        }

        if (dto.getMaxUsos() != null &&
                dto.getMaxUsos() < cupon.getUsosActuales()) {
            throw new RuntimeException("Max usos menor a los usos actuales");
        }

        cupon.setCodigo(dto.getCodigo());
        cupon.setDescuento(dto.getDescuento());
        cupon.setTipo(dto.getTipo());
        cupon.setActivo(dto.getActivo());
        cupon.setVencimiento(dto.getVencimiento());

        if (dto.getMaxUsos() != null) {
            cupon.setMaxUsos(dto.getMaxUsos());
        }

        return toDTO(cuponRepo.save(cupon));
    }

    // Eliminar cupón
    public void eliminar(String id, String empresaId) {

        Cupon cupon = cuponRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Cupón no encontrado"));

        if (!cupon.getEmpresa().getIdEmpresa().equals(empresaId)) {
            throw new RuntimeException("No pertenece a esta empresa");
        }

        cuponRepo.delete(cupon);
    }

    // Mapper
    private CuponDTO toDTO(Cupon c) {
        CuponDTO dto = new CuponDTO();

        dto.setId(c.getId());
        dto.setCodigo(c.getCodigo());
        dto.setDescuento(c.getDescuento());
        dto.setTipo(c.getTipo());
        dto.setActivo(c.getActivo());
        dto.setVencimiento(c.getVencimiento());
        dto.setMaxUsos(c.getMaxUsos());
        dto.setUsosActuales(c.getUsosActuales());

        dto.setEmpresaId(c.getEmpresa().getIdEmpresa());
        dto.setEmpresaNombre(c.getEmpresa().getNombreComercial()); // usa nombre real si existe

        return dto;
    }
}


