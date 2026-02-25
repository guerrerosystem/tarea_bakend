package com.ventas.post.api.service;


import com.ventas.post.api.model.*;
import com.ventas.post.api.model.Dto.ProductoConNombresDTO;
import com.ventas.post.api.model.Dto.ProductoPostDTO;
import com.ventas.post.api.repository.CategoriaRepository;
import com.ventas.post.api.repository.MarcaRepository;
import com.ventas.post.api.repository.ProductoRepository;
import com.ventas.post.api.repository.UnidadRepository;
import lombok.extern.java.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository repository;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private MarcaRepository marcaRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private UnidadRepository unidadRepository;
    @Autowired
    private MonedaService monedaService;



    public List<Productos> listar() {
        return repository.findByIdEmpresa(usuarioService.obtenerPersonalAutenticado().getIdEmpresa());
    }
//    public List<ProductoPostDTO> listarProductosDTO() {
//        String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();
//        String simboloMoneda = monedaService.obtenerSimboloMonedaActiva();
//
//        List<Productos> productos = repository.findByIdEmpresa(idEmpresa);
//
//        return productos.stream().map(p ->
//                new ProductoPostDTO(
//                        p.getId(),
//                        p.getNombre(),
//                        p.getCantidad(),
//                        p.getPrecio(),
//                        simboloMoneda,
//                        p.getImagen()
//                )
//        ).collect(Collectors.toList());
//    }
public List<ProductoPostDTO> listarProductosDTO(String idCategoria, String idMarca) {

    String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();
    String simboloMoneda = monedaService.obtenerSimboloMonedaActiva();

    List<Productos> productos;

    if (idCategoria != null && !idCategoria.isEmpty()) {
        productos = repository.findByIdEmpresaAndIdCategoria(idEmpresa, idCategoria);

    } else if (idMarca != null && !idMarca.isEmpty()) {
        productos = repository.findByIdEmpresaAndIdMarca(idEmpresa, idMarca);

    } else {
        productos = repository.findByIdEmpresaAndDestacado(idEmpresa,true);
    }

    return productos.stream()
            .map(p -> new ProductoPostDTO(
                    p.getId(),
                    p.getNombre(),
                    p.getCantidad(),
                    p.getPrecio(),
                    simboloMoneda,
                    p.getImagen()
            ))
            .collect(Collectors.toList());
}



    public List<ProductoConNombresDTO> listarProductos() {
        String simboloMoneda = monedaService.obtenerSimboloMonedaActiva();

        String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();

        List<Productos> productos = repository.findByIdEmpresa(idEmpresa);

        return productos.stream().map(p -> {
            Marca marca = marcaRepository.findById(p.getIdMarca()).orElse(null);
            Categoria categoria = categoriaRepository.findById(p.getIdCategoria()).orElse(null);
            Unidad unidad = unidadRepository.findById(p.getIdUnidad()).orElse(null);

            return ProductoConNombresDTO.builder()
                    .id(p.getId())
                    .nombre(p.getNombre())
                    .codigo(p.getCodigo())
                    .tipo(p.getTipo())
                    .nombreMarca(marca != null ? marca.getNombre() : "Marca eliminada")
                    .nombreCategoria(categoria != null ? categoria.getNombre() : "Categoría eliminada")
                    .nombreunidad(unidad != null ? unidad.getNombre() : "Unidad eliminada")
                    .idUnidad(p.getIdUnidad())
                    .idUnidadCompra(p.getIdUnidadCompra())
                    .idUnidadVenta(p.getIdUnidadVenta())
                    .costo(p.getCosto())
                    .precio(p.getPrecio())
                    .cantidad(p.getCantidad())
                    .cantidadAlerta(p.getCantidadAlerta())
                    .promocion(p.getPromocion())
                    .precioPromocion(p.getPrecioPromocion())
                    .fechaInicio(p.getFechaInicio())
                    .ultimaFecha(p.getUltimaFecha())
                    .metodoImpuesto(p.getMetodoImpuesto())
                    .imagen(p.getImagen())
                    .archivo(p.getArchivo())
                    .esVariante(p.getEsVariante())
                    .esLote(p.getEsLote())
                    .esPrecioDiferencial(p.getEsPrecioDiferencial())
                    .destacado(p.getDestacado())
                    .estaActivo(p.getEstaActivo())
                    .creadoEn(p.getCreadoEn())
                    .idEmpresa(p.getIdEmpresa())
                    .idImpuesto(p.getIdImpuesto())
                    .idCategoria(p.getIdCategoria())
                    .idMarca(p.getIdMarca())
                    .detallesProducto(p.getDetallesProducto())
                    .simboloMoneda(simboloMoneda)
                    .simbologiaCodigoBarras(p.getSimbologiaCodigoBarras())
                    .build();
        }).collect(Collectors.toList());
    }

    public List<ProductoConNombresDTO> listarProductosConStockBajo() {
        String simboloMoneda = monedaService.obtenerSimboloMonedaActiva();
        String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();

        // Obtener todos los productos de la empresa
        List<Productos> productos = repository.findByIdEmpresa(idEmpresa);

        // Filtrar productos con stock bajo (cantidad < cantidadAlerta)
        return productos.stream()
                .filter(p -> {
                    if (p.getCantidad() == null || p.getCantidadAlerta() == null) return false;
                    return p.getCantidad().compareTo(p.getCantidadAlerta()) < 0;

                })
                .map(p -> {
                    Marca marca = marcaRepository.findById(p.getIdMarca()).orElse(null);
                    Categoria categoria = categoriaRepository.findById(p.getIdCategoria()).orElse(null);
                    Unidad unidad = unidadRepository.findById(p.getIdUnidad()).orElse(null);

                    return ProductoConNombresDTO.builder()
                            .id(p.getId())
                            .nombre(p.getNombre())
                            .codigo(p.getCodigo())
                            .tipo(p.getTipo())
                            .nombreMarca(marca != null ? marca.getNombre() : "Marca eliminada")
                            .nombreCategoria(categoria != null ? categoria.getNombre() : "Categoría eliminada")
                            .nombreunidad(unidad != null ? unidad.getNombre() : "Unidad eliminada")

                            .idUnidad(p.getIdUnidad())
                            .idUnidadCompra(p.getIdUnidadCompra())
                            .idUnidadVenta(p.getIdUnidadVenta())
                            .costo(p.getCosto())
                            .precio(p.getPrecio())
                            .cantidad(p.getCantidad())
                            .cantidadAlerta(p.getCantidadAlerta())
                            .promocion(p.getPromocion())
                            .precioPromocion(p.getPrecioPromocion())
                            .fechaInicio(p.getFechaInicio())
                            .ultimaFecha(p.getUltimaFecha())
                            .metodoImpuesto(p.getMetodoImpuesto())
                            .imagen(p.getImagen())
                            .archivo(p.getArchivo())
                            .esVariante(p.getEsVariante())
                            .esLote(p.getEsLote())
                            .esPrecioDiferencial(p.getEsPrecioDiferencial())
                            .destacado(p.getDestacado())
                            .estaActivo(p.getEstaActivo())
                            .creadoEn(p.getCreadoEn())
                            .idEmpresa(p.getIdEmpresa())
                            .idImpuesto(p.getIdImpuesto())
                            .idCategoria(p.getIdCategoria())
                            .idMarca(p.getIdMarca())
                            .detallesProducto(p.getDetallesProducto())
                            .simboloMoneda(simboloMoneda)
                            .build();
                })
                .collect(Collectors.toList());
    }


    public Optional<Productos> obtenerPorId(String id) {
        return repository.findById(id);
    }

//    public Productos registrar(Productos p) {
//
//        if (repository.findByCodigo(p.getCodigo()).isPresent()) {
//            throw new IllegalArgumentException("Ya existe un producto con el código");
//        }
//
//        // Aquí estás asignando el idEmpresa del usuario autenticado al producto
//        p.setIdEmpresa(usuarioService.obtenerPersonalAutenticado().getIdEmpresa());
//        p.setIdPadre(usuarioService.obtenerPersonalAutenticado().getIdPadre());
//
//        return repository.save(p);
//    }
public Productos registrar(Productos p) {

    String idEmpresa = usuarioService.obtenerPersonalAutenticado().getIdEmpresa();

    // Validar código duplicado por empresa
    if (repository.findByCodigoAndIdEmpresa(p.getCodigo(), idEmpresa).isPresent()) {
        throw new IllegalArgumentException("Ya existe un producto con el código: " + p.getCodigo());
    }

    // Validar nombre duplicado por empresa
    if (repository.findByNombreAndIdEmpresa(p.getNombre(), idEmpresa).isPresent()) {
        throw new IllegalArgumentException("Ya existe un producto con el nombre: " + p.getNombre());
    }

    p.setIdEmpresa(idEmpresa);
    p.setIdPadre(usuarioService.obtenerPersonalAutenticado().getIdPadre());

    return repository.save(p);
}



    public Productos actualizar(Productos p) {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idEmpresaUsuario = usuario.getIdEmpresa();

        Optional<Productos> productoExistente = repository.findById(p.getId());

        if (productoExistente.isPresent()) {
            Productos productoBD = productoExistente.get();

            if (!productoBD.getIdEmpresa().equals(idEmpresaUsuario)) {
                return null; // No pertenece a la misma empresa
            }

            // Asegura que no se modifique el idEmpresa
            p.setIdEmpresa(idEmpresaUsuario);

            // Mantener campos que NO deben cambiar
            p.setCantidad(productoBD.getCantidad()); // 👈 aquí preservas el campo cantidad

            // Puedes agregar más campos protegidos si deseas
            // p.setCreadoEn(productoBD.getCreadoEn());

            return repository.save(p);
        }

        return null; // No existe el producto
    }



    public boolean eliminar(String id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }

    public List<Productos> buscarPorCodigoONombre(String filtro) {
        return repository.findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(filtro, filtro);
    }

}