package com.ventas.post.api.service;

import com.ventas.post.api.model.*;
import com.ventas.post.api.model.Dto.CarritoItemDTO;
import com.ventas.post.api.model.emuns.TipoDescuento;
import com.ventas.post.api.repository.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class CarritoTenpVentaService {


    private final CarritoTemporalRepository repository;
    private final CarritoVentaRepository carritoVentaRepo;
    private final UsuarioService usuarioService;
    private final ProductoRepository productoRepository;
    private final CajaRepository cajaRepo;
    private final ImpuestoRepository impuestoRepo;
    private final CuponRepository cuponRepository;



    @Transactional
    public CarritoTemporal agregarItem(CarritoTemporal nuevoItem) {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        nuevoItem.setIdUsuario(usuario.getId());

        Caja caja = cajaRepo.findByIdUsuarioAndIdEmpresaAndEstado(
                usuario.getId(),
                usuario.getIdEmpresa(),
                "ABIERTA"
        ).orElseThrow(() -> new RuntimeException("No tienes una caja abierta"));

        nuevoItem.setIdCaja(caja.getId());

        Productos producto = productoRepository.findById(nuevoItem.getIdProducto())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        Optional<CarritoTemporal> existente =
                repository.findByIdUsuarioAndIdProducto(usuario.getId(), nuevoItem.getIdProducto());

        CarritoTemporal resultado;

        if (existente.isPresent()) {

            CarritoTemporal itemExistente = existente.get();
            BigDecimal cantidadTotal = itemExistente.getCantidad().add(nuevoItem.getCantidad());

            if (cantidadTotal.compareTo(producto.getCantidad()) > 0) {
                throw new RuntimeException("Stock insuficiente");
            }

            itemExistente.setCantidad(cantidadTotal);
            resultado = repository.save(itemExistente);

        } else {

            if (nuevoItem.getCantidad().compareTo(producto.getCantidad()) > 0) {
                throw new RuntimeException("Stock insuficiente");
            }

            resultado = repository.save(nuevoItem);
        }

        recalcularCarrito(usuario.getId());
        return resultado;
    }

    /* =======================================================
       RECALCULAR CARRITO (CLAVE DEL SISTEMA)
    ======================================================= */
    @Transactional
    public void recalcularCarrito(String idUsuario) {

        List<CarritoTemporal> items = repository.findByIdUsuario(idUsuario);

        if (items.isEmpty()) {
            carritoVentaRepo.deleteByIdUsuario(idUsuario);
            return;
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal impuestoTotal = BigDecimal.ZERO;

        for (CarritoTemporal item : items) {

            BigDecimal subtotalLinea =
                    item.getCantidad().multiply(item.getPrecioUnitario());

            subtotal = subtotal.add(subtotalLinea);

            Productos producto = productoRepository.findById(item.getIdProducto()).orElseThrow();
            Impuesto impuesto = impuestoRepo.findById(producto.getIdImpuesto()).orElseThrow();

            BigDecimal porcentaje =
                    impuesto.getPorcentaje().divide(BigDecimal.valueOf(100));

            if (porcentaje.compareTo(BigDecimal.ZERO) > 0) {

                BigDecimal divisor = BigDecimal.ONE.add(porcentaje);
                BigDecimal base = subtotalLinea.divide(divisor, 2, RoundingMode.HALF_UP);
                BigDecimal montoImpuesto = subtotalLinea.subtract(base);

                impuestoTotal = impuestoTotal.add(montoImpuesto);
            }
        }

        CarritoVenta carritoVenta = carritoVentaRepo
                .findByIdUsuario(idUsuario)
                .orElse(CarritoVenta.builder()
                        .idUsuario(idUsuario)
                        .subtotal(BigDecimal.ZERO)
                        .descuento(BigDecimal.ZERO)
                        .impuesto(BigDecimal.ZERO)
                        .total(BigDecimal.ZERO)
                        .build());

        // 🔥 RECALCULAR DESCUENTO SI HAY CUPON
        BigDecimal descuento = BigDecimal.ZERO;

        if (carritoVenta.getIdCupon() != null) {

            Cupon cupon = cuponRepository.findById(carritoVenta.getIdCupon())
                    .orElse(null);

            if (cupon != null && cupon.getActivo()) {

                if (cupon.getTipo() == TipoDescuento.PORCENTAJE) {

                    descuento = subtotal.multiply(
                            cupon.getDescuento()
                                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
                    );

                } else {

                    descuento = cupon.getDescuento();

                    if (descuento.compareTo(subtotal) > 0) {
                        descuento = subtotal;
                    }
                }
            }
        }

        BigDecimal totalFinal = subtotal
                .subtract(descuento)
                .add(impuestoTotal);

        carritoVenta.setSubtotal(subtotal);
        carritoVenta.setImpuesto(impuestoTotal);
        carritoVenta.setDescuento(descuento);
        carritoVenta.setTotal(totalFinal);

        carritoVentaRepo.save(carritoVenta);
    }

    /* =======================================================
       APLICAR CUPON
    ======================================================= */
   /* =======================================================
   APLICAR CUPON PROFESIONAL
======================================================= */
    @Transactional
    public void aplicarCupon(String codigoCupon) {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();

        CarritoVenta carrito = carritoVentaRepo
                .findByIdUsuario(usuario.getId())
                .orElseThrow(() -> new RuntimeException("Carrito no encontrado"));

        Cupon cupon = cuponRepository
                .findByCodigoAndEmpresaIdEmpresa(codigoCupon, usuario.getIdEmpresa())
                .orElseThrow(() -> new RuntimeException("Cupón no existe"));

        // 🔴 Validaciones profesionales

        if (!cupon.getActivo()) {
            throw new RuntimeException("Cupón inactivo");
        }

        if (cupon.getVencimiento() != null &&
                cupon.getVencimiento().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Cupón vencido");
        }

        if (cupon.getUsosActuales() >= cupon.getMaxUsos()) {
            throw new RuntimeException("Cupón alcanzó el máximo de usos");
        }

        BigDecimal subtotal = carrito.getSubtotal();
        BigDecimal descuentoCalculado = BigDecimal.ZERO;

        // 🔵 Calcular descuento
        if (cupon.getTipo() == TipoDescuento.PORCENTAJE) {

            descuentoCalculado = subtotal.multiply(
                    cupon.getDescuento()
                            .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)
            );

        } else if (cupon.getTipo() == TipoDescuento.FIJO) {

            descuentoCalculado = cupon.getDescuento();

            // evitar descuento mayor al subtotal
            if (descuentoCalculado.compareTo(subtotal) > 0) {
                descuentoCalculado = subtotal;
            }
        }

        BigDecimal nuevoTotal = subtotal.subtract(descuentoCalculado);

        carrito.setIdCupon(cupon.getId());
        carrito.setDescuento(descuentoCalculado);
        carrito.setTotal(nuevoTotal);

        carritoVentaRepo.save(carrito);
    }

 //listar
     public List<CarritoItemDTO> listarItemsPorUsuarioDTO() {
    Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
    List<CarritoTemporal> items = repository.findByIdUsuario(usuario.getId());

    return items.stream().map(item -> {
        Productos producto = productoRepository.findById(item.getIdProducto()).orElse(null);
        return new CarritoItemDTO(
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

    /* =======================================================
       ELIMINAR ITEM
    ======================================================= */
    @Transactional
    public void eliminarItem(String id) {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();

        repository.deleteById(id);

        recalcularCarrito(usuario.getId());
    }

    /* =======================================================
       ACTUALIZAR CANTIDAD
    ======================================================= */
    @Transactional
    public CarritoTemporal actualizarCantidad(String idCarrito, BigDecimal nuevaCantidad) {

        CarritoTemporal item = repository.findById(idCarrito)
                .orElseThrow(() -> new RuntimeException("Item no encontrado"));

        Productos producto = productoRepository.findById(item.getIdProducto())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        if (nuevaCantidad.compareTo(producto.getCantidad()) > 0) {
            throw new RuntimeException("Stock insuficiente");
        }

        item.setCantidad(nuevaCantidad);

        CarritoTemporal actualizado = repository.save(item);

        recalcularCarrito(item.getIdUsuario());

        return actualizado;
    }

    /* =======================================================
       CANCELAR VENTA
    ======================================================= */
    @Transactional
    public void cancelarVenta() {

        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();

        repository.deleteAll(repository.findByIdUsuario(usuario.getId()));
        carritoVentaRepo.deleteByIdUsuario(usuario.getId());
    }


//    private final CarritoTemporalRepository repository;
//
//    private final UsuarioService usuarioService;
//
//
//    private final  ProductoRepository productoRepository;
//    private final CajaRepository cajaRepo;
//
//
//public CarritoTemporal agregarItem(CarritoTemporal nuevoItem) {
//    Usuarios usuarioAutenticado = usuarioService.obtenerPersonalAutenticado();
//    nuevoItem.setIdUsuario(usuarioAutenticado.getId());
//
//    // 1️⃣ Buscar caja abierta
//    Caja caja = cajaRepo.findByIdUsuarioAndIdEmpresaAndEstado(
//            usuarioAutenticado.getId(),
//            usuarioAutenticado.getIdEmpresa(),
//            "ABIERTA"
//    ).orElseThrow(() -> new RuntimeException("No tienes una caja abierta"));
//
//    // 2️⃣ Asociar el idCaja al carrito temporal
//    nuevoItem.setIdCaja(caja.getId());
//
//    // 3️⃣ Validar producto y stock
//    Productos producto = productoRepository.findById(nuevoItem.getIdProducto())
//            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
//
//    Optional<CarritoTemporal> existente = repository.findByIdUsuarioAndIdProducto(
//            nuevoItem.getIdUsuario(), nuevoItem.getIdProducto()
//    );
//
//    if (existente.isPresent()) {
//        CarritoTemporal itemExistente = existente.get();
//        BigDecimal cantidadTotal = itemExistente.getCantidad().add(nuevoItem.getCantidad());
//
//        if (cantidadTotal.compareTo(producto.getCantidad()) > 0) {
//            throw new RuntimeException("Stock insuficiente para el producto");
//        }
//
//        itemExistente.setCantidad(cantidadTotal);
//        return repository.save(itemExistente);
//    } else {
//        if (nuevoItem.getCantidad().compareTo(producto.getCantidad()) > 0) {
//            throw new RuntimeException("Stock insuficiente para el producto");
//        }
//        return repository.save(nuevoItem);
//    }
//}
//
//
//    public List<CarritoItemDTO> listarItemsPorUsuarioDTO() {
//    Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
//    List<CarritoTemporal> items = repository.findByIdUsuario(usuario.getId());
//
//    return items.stream().map(item -> {
//        Productos producto = productoRepository.findById(item.getIdProducto()).orElse(null);
//        return new CarritoItemDTO(
//                item.getId(),
//                item.getIdProducto(),
//                producto != null ? producto.getNombre() : "No encontrado",
//                producto != null ? producto.getCodigo() : "No encontrado",
//                item.getCantidad(),
//                item.getPrecioUnitario(),
//                item.getFechaAgregado()
//        );
//    }).collect(Collectors.toList());
//}
//
//
//    public void eliminarItem(String id) {
//        repository.deleteById(id);
//    }
//
//    @Transactional
//    public void cancelarVenta() {
//        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
//        List<CarritoTemporal> items = repository.findByIdUsuario(usuario.getId());
//
//        if (!items.isEmpty()) {
//            repository.deleteAll(items);
//        }
//    }
//
//    @Transactional
//    public CarritoTemporal actualizarCantidad(String idCarrito, BigDecimal nuevaCantidad) {
//        CarritoTemporal item = repository.findById(idCarrito)
//                .orElseThrow(() -> new RuntimeException("Item no encontrado en el carrito"));
//
//        Productos producto = productoRepository.findById(item.getIdProducto())
//                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
//
//        // Validar que la nueva cantidad no supere el stock
//        if (nuevaCantidad.compareTo(producto.getCantidad()) > 0) {
//            throw new RuntimeException("Stock insuficiente para actualizar la cantidad");
//        }
//
//        item.setCantidad(nuevaCantidad);
//        repository.save(item);
//        return item;
//    }
//


}
