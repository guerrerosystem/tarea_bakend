package com.ventas.post.api.service;

import com.ventas.post.api.model.*;
import com.ventas.post.api.model.Dto.CompraDTO;
import com.ventas.post.api.model.Dto.CompraDetalleDTO;
import com.ventas.post.api.model.Dto.ProductoDetalleDTO;
import com.ventas.post.api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CompraService {

    @Autowired
    private CarritoTemporalCompraRepository carritoRepo;

    @Autowired
    private CompraRepository ventaRepo;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private ProductoRepository productoRepo;
    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private FacturadorRepository facturadorRepository;
    @Autowired
    private SerieDocumentoRepository serieDocumentoRepo;
    @Autowired
    private MetodoPagoRepository metodoPagoRepository;
    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private ProveedorRepository proveedorRepository;
    @Autowired
    private AlmacenRepository almacenRepository;

    @Transactional
    public SerieDocumento obtenerOCrearSerieDocumento(String tipoDocumento, String idFacturador, String idEmpresa) {
        return serieDocumentoRepo.findByTipoDocumentoAndIdFacturadorAndIdEmpresa(tipoDocumento, idFacturador, idEmpresa)
                .orElseGet(() -> {
                    SerieDocumento nuevaSerie = new SerieDocumento();
                    nuevaSerie.setTipoDocumento(tipoDocumento);
                    // Aquí puedes definir la lógica para asignar la serie inicial según empresa, tipo, etc.
                    // Por ejemplo, para boleta "B001"
                    if ("boleta".equalsIgnoreCase(tipoDocumento)) {
                        nuevaSerie.setSerie("B001");
                    } else if ("factura".equalsIgnoreCase(tipoDocumento)) {
                        nuevaSerie.setSerie("F001");
                    } else {
                        nuevaSerie.setSerie("GEN001"); // genérico o default
                    }
                    nuevaSerie.setNumeroActual(0);
                    nuevaSerie.setIdFacturador(idFacturador);
                    nuevaSerie.setIdEmpresa(idEmpresa);
                    return serieDocumentoRepo.save(nuevaSerie);
                });
    }

    @Transactional
    public void registrarCompra(String idProveedor,
                                String idAlmacen,
                                String observacion,
                                String metodoPago,
                                BigDecimal pagoCliente,
                                BigDecimal vueltoCliente) {

        // 1. Obtener usuario autenticado
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        String idUsuario = usuario.getId();
        String idEmpresa = usuario.getIdEmpresa();
        Integer idPadre = usuario.getIdPadre();

        // 2. Obtener carrito temporal
        List<CarritoTemporalCompra> carrito = carritoRepo.findByIdUsuario(idUsuario);
        if (carrito.isEmpty()) {
            throw new RuntimeException("Carrito vacío");
        }

        // 3. Calcular subtotal y total de unidades compradas
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalUnidadesCompradas = BigDecimal.ZERO;

        for (CarritoTemporalCompra item : carrito) {
            BigDecimal cantidad = item.getCantidad() != null ? item.getCantidad() : BigDecimal.ZERO;
            BigDecimal precioUnitario = item.getPrecioUnitario() != null ? item.getPrecioUnitario() : BigDecimal.ZERO;

            subtotal = subtotal.add(cantidad.multiply(precioUnitario));
            totalUnidadesCompradas = totalUnidadesCompradas.add(cantidad);
        }

        // 4. Descuentos/impuestos desactivados
        BigDecimal descuentoTotal = BigDecimal.ZERO;
        BigDecimal impuestoTotal = BigDecimal.ZERO;
        BigDecimal totalFinal = subtotal;

        // 5. Obtener o crear serie para boleta
        SerieDocumento serie = obtenerOCrearSerieDocumento("boleta", idUsuario, idEmpresa);

        // 6. Calcular nuevo correlativo
        int nuevoCorrelativo = serie.getNumeroActual() + 1;
        if (nuevoCorrelativo > 99999999) {
            throw new RuntimeException("Se alcanzó el límite de correlativos para la serie: " + serie.getSerie());
        }

        // 7. Guardar nuevo correlativo
        serie.setNumeroActual(nuevoCorrelativo);
        serieDocumentoRepo.save(serie);

        // 8. Separar serie y número (por tu estructura de tabla)
        String serieBoleta = serie.getSerie(); // ej. 'B001'
        String numeroDocumento = String.format("%08d", nuevoCorrelativo); // ej. '00000023'

        // 9. Crear compra
        Compra compra = Compra.builder()
                .idUsuario(idUsuario)
                .idEmpresa(idEmpresa)
                .idPadre(idPadre)
                .observacion(observacion)
                .anulada(false)
                .idMetodoPago(metodoPago)
                .fechaCompra(LocalDateTime.now())
                .tipoDocumento("boleta")
                .serie(serieBoleta)
                .numeroDocumento(numeroDocumento)
                .descuentoTotal(descuentoTotal)
                .impuestoTotal(impuestoTotal)
                .total(totalFinal)
                .clientePago(pagoCliente)
                .vuelto(vueltoCliente)
                .idProveedor(idProveedor)
                .idAlmacen(idAlmacen)
                .cantidad(totalUnidadesCompradas)
                .build();

        // 10. Crear detalles y actualizar stock
        List<DetalleCompra> detalles = new ArrayList<>();
        for (CarritoTemporalCompra item : carrito) {
            BigDecimal cantidad = item.getCantidad() != null ? item.getCantidad() : BigDecimal.ZERO;
            BigDecimal precioUnitario = item.getPrecioUnitario() != null ? item.getPrecioUnitario() : BigDecimal.ZERO;
            BigDecimal itemSubtotal = cantidad.multiply(precioUnitario);

            Productos producto = productoRepo.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

            BigDecimal stockActual = producto.getCantidad() != null ? producto.getCantidad() : BigDecimal.ZERO;
            producto.setCantidad(stockActual.add(cantidad));
            productoRepo.save(producto);

            DetalleCompra detalle = DetalleCompra.builder()
                    .compra(compra)
                    .idProducto(item.getIdProducto())
                    .cantidad(cantidad)
                    .precioUnitario(precioUnitario)
                    .subtotal(itemSubtotal)
                    .build();

            detalles.add(detalle);
        }

        compra.setDetalles(detalles);

        // 11. Guardar compra
        ventaRepo.save(compra);

        // 12. Vaciar carrito
        carritoRepo.deleteAll(carrito);
    }


    public List<CompraDTO> listarVentasDTO() {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        // Buscar compras solo de esa empresa
        List<Compra> ventas = ventaRepo.findByIdEmpresa(usuario.getIdEmpresa());

        return ventas.stream().map(venta -> {
            // Obtener el usuario que hizo la venta
            Usuarios usuarioVendedor = usuarioRepository.findById(venta.getIdUsuario()).orElse(null);
            String nombreUsuario = usuarioVendedor != null ? usuarioVendedor.getNombres() : "Desconocido";

            // Obtener el cliente
            Proveedor provedor = proveedorRepository.findById(venta.getIdProveedor()).orElse(null);
            String nombreProvedor = provedor != null ? provedor.getNombre() : "Cliente no proevedor";

            MetodoPago metodoPago =metodoPagoRepository.findById(venta.getIdMetodoPago()).orElse(null);
            String nombremetodoPago = metodoPago != null ? metodoPago.getNombre() : "no eocntro tipo de venta";

            // Armar número de boleta
            String numeroBoleta = venta.getSerie() + "-" + venta.getNumeroDocumento();

            return new CompraDTO(
                    venta.getId(),
                    venta.getFechaCompra(),
                    numeroBoleta,
                    nombreUsuario,
                    nombreProvedor,
                    venta.getTotal(),
                    nombremetodoPago,
                    venta.getCantidad(),
                    venta.getAnulada()
            );
        }).collect(Collectors.toList());
    }

    @Transactional
    public CompraDetalleDTO obtenerDetalleCompraPorId(String idCompra) {
        Compra compra = ventaRepo.findById(idCompra)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada con ID: " + idCompra));

        // Buscar datos relacionados
        Usuarios usuario = usuarioRepository.findById(compra.getIdUsuario()).orElse(null);
        Proveedor proveedor = proveedorRepository.findById(compra.getIdProveedor()).orElse(null);
        Almacen almacen = almacenRepository.findById(compra.getIdAlmacen()).orElse(null);
        MetodoPago metodoPago = metodoPagoRepository.findById(compra.getIdMetodoPago()).orElse(null);

        // Mapear los productos
        List<ProductoDetalleDTO> detallesDTO = compra.getDetalles().stream().map(detalle -> {
            Productos producto = productoRepo.findById(detalle.getIdProducto()).orElse(null);
            String nombreProducto = producto != null ? producto.getNombre() : "Producto eliminado";
            return ProductoDetalleDTO.builder()
                    .nombreProducto(nombreProducto)
                    .cantidad(detalle.getCantidad())
                    .precioUnitario(detalle.getPrecioUnitario())
                    .subtotal(detalle.getSubtotal())
                    .build();
        }).collect(Collectors.toList());

        return CompraDetalleDTO.builder()
                .idCompra(compra.getId())
                .numeroDocumento(compra.getSerie() + "-" + compra.getNumeroDocumento())
                .fechaCompra(compra.getFechaCompra())
                .nombreProveedor(proveedor != null ? proveedor.getNombre() : "Proveedor eliminado")
                .nombreAlmacen(almacen != null ? almacen.getNombre() : "Almacén eliminado")
                .nombreUsuario(usuario != null ? usuario.getNombres() : "Usuario eliminado")
                .metodoPago(metodoPago != null ? metodoPago.getNombre() : "Desconocido")
                .observacion(compra.getObservacion())
                .total(compra.getTotal())
                .pagoCliente(compra.getClientePago())
                .vueltoCliente(compra.getVuelto())
                .detalles(detallesDTO)
                .build();
    }

    @Transactional
    public void anularCompra(String idCompra, String motivo) {
        Compra compra = ventaRepo.findById(idCompra)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada"));

        if (compra.getAnulada()) {
            throw new RuntimeException("La compra ya está anulada");
        }

        // 1. Revertir stock (restar lo que se había sumado en la compra)
        for (DetalleCompra detalle : compra.getDetalles()) {
            Productos producto = productoRepo.findById(detalle.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + detalle.getIdProducto()));

            BigDecimal stockActual = producto.getCantidad() != null ? producto.getCantidad() : BigDecimal.ZERO;
            BigDecimal cantidadDetalle = detalle.getCantidad() != null ? detalle.getCantidad() : BigDecimal.ZERO;

            if (stockActual.compareTo(cantidadDetalle) < 0) {
                throw new RuntimeException("No se puede anular la compra. El stock actual del producto ID "
                        + producto.getId() + " es menor que la cantidad comprada");
            }

            producto.setCantidad(stockActual.subtract(cantidadDetalle));
            productoRepo.save(producto);
        }

        // 2. Marcar compra como anulada
        compra.setAnulada(true);

        // 3. Agregar motivo a la observación con fecha/hora
        String obsAnterior = compra.getObservacion() != null ? compra.getObservacion() : "";
        String detalleAnulacion = String.format(" | ANULADA el %s: %s",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                motivo
        );
        compra.setObservacion(obsAnterior + detalleAnulacion);

        // 4. Guardar compra
        ventaRepo.save(compra);
    }


   /* @Transactional(readOnly = true)
    public List<VentaPlanoDTO> listarVentasPlanas() {
        Usuarios usuario = usuarioService.obtenerPersonalAutenticado();
        Long idEmpresa = usuario.getIdEmpresa();

        List<Venta> ventas = ventaRepo.findByIdEmpresaOrderByIdDesc(idEmpresa);
        List<VentaPlanoDTO> resultado = new ArrayList<>();

        for (Venta venta : ventas) {
            String nombreCliente = clienteRepository.findById(venta.getIdCliente())
                    .map(Cliente::getNombres)
                    .orElse("Cliente no encontrado");

            for (DetalleVenta detalle : venta.getDetalles()) {
                String nombreProducto = productoRepo.findById(detalle.getIdProducto())
                        .map(Productos::getNombre)
                        .orElse("Producto no encontrado");

                VentaPlanoDTO dto = new VentaPlanoDTO(
                        detalle.getId(),
                        nombreCliente,
                        venta.getIdMetodoPago(),
                        venta.getObservacion(),
                        venta.getTotal(),
                        venta.getFechaVenta(),
                        nombreProducto,
                        detalle.getCantidad(),
                        detalle.getPrecioUnitario()
                );

                resultado.add(dto);
            }
        }

        return resultado;
    }

    @Transactional
    public VentaDetalleDTO obtenerDetalleVentaPorId(Long idVenta) {
        Venta venta = ventaRepo.findById(idVenta)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + idVenta));

        Usuarios usuario = usuarioRepository.findById(venta.getIdUsuario()).orElse(null);
        Cliente cliente = clienteRepository.findById(venta.getIdCliente()).orElse(null);
        Facturador facturador = facturadorRepository.findById(venta.getIdFacturdor()).orElse(null);
        MetodoPago metodoPago = metodoPagoRepository.findById(venta.getIdMetodoPago()).orElse(null);
        Empresa empresa =empresaRepository.findById(venta.getIdEmpresa()).orElse(null);


        List<ProductoDetalleDTO> detallesDTO = venta.getDetalles().stream().map(detalle -> {
            Productos producto = productoRepo.findById(detalle.getIdProducto()).orElse(null);
            String nombreProducto = producto != null ? producto.getNombre() : "Producto eliminado";
            return ProductoDetalleDTO.builder()
                    .nombreProducto(nombreProducto)
                    .cantidad(detalle.getCantidad())
                    .precioUnitario(detalle.getPrecioUnitario())
                    .subtotal(detalle.getSubtotal())
                    .build();
        }).collect(Collectors.toList());

        return VentaDetalleDTO.builder()
                .idVenta(venta.getId())
                .numeroDocumento(venta.getSerie() + "-" + venta.getNumeroDocumento())
                .fechaVenta(venta.getFechaVenta())
                .nombreEmpresa(empresa != null ? empresa.getNombreComercial() : "Sin Empresa")
                .nombreFacturador(facturador != null ? facturador.getNombre() : "Sin facturador")
                .nombreCliente(cliente != null ? cliente.getNombres() : "Sin cliente")
                .nombreUsuarioVendedor(usuario != null ? usuario.getNombres() : "Desconocido")
                .metodoPago(metodoPago != null ? metodoPago.getNombre() : "Desconocido")
                .total(venta.getTotal())
                .detalles(detallesDTO)
                .build();
    }*/
}
