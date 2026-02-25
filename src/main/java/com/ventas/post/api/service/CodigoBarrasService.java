package com.ventas.post.api.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.ventas.post.api.model.Productos;
import com.ventas.post.api.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

//@Service
//public class CodigoBarrasService {
//
//    @Value("${file.barcodes-dir}")
//    private String barcodeDir;
//
//    @Autowired
//    private ProductoRepository productoRepository;
//
//    // ==========================================================
//    // 1) GENERAR O ACTUALIZAR CÓDIGO DE BARRAS POR CÓDIGO PRODUCTO
//    // ==========================================================
//    public Productos generarPorCodigoProducto(String codigoProducto) {
//
//        Productos producto = productoRepository.findByCodigo(codigoProducto)
//                .orElseThrow(() -> new RuntimeException("Producto no encontrado con código: " + codigoProducto));
//
//        try {
//            // nombre del archivo
//            String fileName = codigoProducto + "_code128.png";
//            String fullPath = barcodeDir + fileName;
//
//            // generar código 128
//            BitMatrix matrix = new MultiFormatWriter().encode(
//                    codigoProducto,
//                    BarcodeFormat.CODE_128,
//                    350,
//                    150
//            );
//
//            Path path = Paths.get(fullPath);
//
//            // si existe la imagen previa → eliminar
//            if (Files.exists(path)) {
//                Files.delete(path);
//            }
//
//            // guardar nueva imagen
//            MatrixToImageWriter.writeToPath(matrix, "PNG", path);
//
//            // actualizar BD
//            producto.setSimbologiaCodigoBarras(fileName);
//
//            return productoRepository.save(producto);
//
//        } catch (Exception e) {
//            throw new RuntimeException("Error al generar código de barras", e);
//        }
//    }
//
//
//    // =================================================================
//    // 2) LISTAR / MOSTRAR LA IMAGEN DEL CÓDIGO DE BARRAS
//    // =================================================================
//    public byte[] mostrarImagen(String fileName) throws IOException {
//
//        Path path = Paths.get(barcodeDir + fileName);
//
//        if (!Files.exists(path)) {
//            throw new IOException("Imagen no encontrada: " + fileName);
//        }
//
//        return Files.readAllBytes(path);
//    }

@Service
public class CodigoBarrasService {

    @Autowired
    private ProductoRepository productoRepository;

    // ==========================================================
    // 1) GENERAR O ACTUALIZAR CÓDIGO DE BARRAS (BASE64) POR PRODUCTO
    // ==========================================================


    public Productos generarPorCodigoProducto(String codigoProducto) {

        Productos producto = productoRepository.findByCodigo(codigoProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado con código: " + codigoProducto)
                );

        try {
            // =========================
            // 1) GENERAR CÓDIGO BARRAS
            // =========================
            BitMatrix matrix = new MultiFormatWriter().encode(
                    codigoProducto,
                    BarcodeFormat.CODE_128,
                    350,
                    120
            );

            BufferedImage barcodeImage = MatrixToImageWriter.toBufferedImage(matrix);

            // =========================
            // 2) CREAR IMAGEN FINAL
            // =========================
            int width = barcodeImage.getWidth();
            int height = barcodeImage.getHeight() + 60;

            BufferedImage finalImage =
                    new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            Graphics2D g = finalImage.createGraphics();

            // fondo blanco
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            // dibujar código de barras
            g.drawImage(barcodeImage, 0, 20, null);

            // =========================
            // 3) TEXTO (PROFESIONAL)
            // =========================
            g.setColor(Color.BLACK);

            // código del producto (arriba)
            g.setFont(new Font("Arial", Font.BOLD, 14));
            drawCenteredText(g, codigoProducto, width, 15);

            // nombre del producto (abajo)
            g.setFont(new Font("Arial", Font.PLAIN, 12));
            drawCenteredText(g, producto.getNombre(), width, height - 10);

            g.dispose();

            // =========================
            // 4) BASE64
            // =========================
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(finalImage, "PNG", baos);

            producto.setSimbologiaCodigoBarras(
                    Base64.getEncoder().encodeToString(baos.toByteArray())
            );

            return productoRepository.save(producto);

        } catch (Exception e) {
            throw new RuntimeException("Error al generar código de barras", e);
        }
    }

    // =========================
    // UTIL: TEXTO CENTRADO
    // =========================
    private void drawCenteredText(Graphics2D g, String text, int width, int y) {
        FontMetrics fm = g.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        g.drawString(text, x, y);
    }

    // =========================
    // OBTENER IMAGEN
    // =========================
    public byte[] obtenerCodigoBarras(String codigoProducto) {

        Productos producto = productoRepository.findByCodigo(codigoProducto)
                .orElseThrow(() ->
                        new RuntimeException("Producto no encontrado con código: " + codigoProducto)
                );

        if (producto.getSimbologiaCodigoBarras() == null) {
            throw new RuntimeException("El producto no tiene código de barras generado");
        }

        return Base64.getDecoder().decode(producto.getSimbologiaCodigoBarras());
    }
}


