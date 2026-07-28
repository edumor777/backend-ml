package com.emr.mercaditolibre.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.emr.mercaditolibre.dto.CompraRequest;
import com.emr.mercaditolibre.dto.CompraResponse;
import com.emr.mercaditolibre.dto.DetalleCompraRequest;
import com.emr.mercaditolibre.dto.DetalleCompraResponse;
import com.emr.mercaditolibre.modelo.ClienteEntity;
import com.emr.mercaditolibre.modelo.DetalleVentaEntity;
import com.emr.mercaditolibre.modelo.ProductoEntity;
import com.emr.mercaditolibre.modelo.VentaEntity;
import com.emr.mercaditolibre.repository.ClienteRepository;
import com.emr.mercaditolibre.repository.ProductoRepository;
import com.emr.mercaditolibre.repository.VentaRepository;

import jakarta.transaction.Transactional;

@Service
public class ProcesarVentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;

    public ProcesarVentaService(VentaRepository ventaRepository,
            ProductoRepository productoRepository,
            ClienteRepository clienteRepository) {
        this.ventaRepository = ventaRepository;
        this.productoRepository = productoRepository;
        this.clienteRepository = clienteRepository;
    }

    /**
     * Mantiene el método original para no romper otras partes del proyecto.
     */
    @Transactional
    public VentaEntity ProcesarVenta(VentaEntity ventaRequest) {
        ventaRequest.setFecha(LocalDateTime.now());
        ventaRequest.setEstadoPago("PENDIENTE");

        double total = 0.0;
        for (DetalleVentaEntity detalle : ventaRequest.getDetalles()) {
            ProductoEntity producto = productoRepository.findById(detalle.getProducto().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado."));

            producto.setStock(producto.getStock() - detalle.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio() * detalle.getCantidad());
            detalle.setVenta(ventaRequest);
            total += detalle.getSubtotal();
        }

        ventaRequest.setTotal(total);
        return ventaRepository.save(ventaRequest);
    }

    /**
     * Procesa el carrito sin cambiar las entidades ni la estructura de las tablas.
     */
    @Transactional
    public CompraResponse procesarCompra(CompraRequest request, String username) {
        if (request == null || request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        ClienteEntity cliente = clienteRepository.findByEmail(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró un cliente asociado al usuario autenticado."));

        VentaEntity venta = new VentaEntity();
        venta.setCliente(cliente);
        venta.setFecha(LocalDateTime.now());
        venta.setEstadoPago("PENDIENTE");

        List<DetalleVentaEntity> detalles = new ArrayList<>();
        double total = 0.0;

        for (DetalleCompraRequest item : request.getDetalles()) {
            if (item == null || item.getProductoId() == null) {
                throw new IllegalArgumentException("Hay un producto inválido en el carrito.");
            }
            if (item.getCantidad() == null || item.getCantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            }

            ProductoEntity producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No existe el producto con id " + item.getProductoId() + "."));

            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            if (stockActual < item.getCantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para " + producto.getNombre()
                                + ". Disponibles: " + stockActual + ".");
            }

            double subtotal = producto.getPrecio() * item.getCantidad();

            DetalleVentaEntity detalle = new DetalleVentaEntity();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);
            detalles.add(detalle);

            producto.setStock(stockActual - item.getCantidad());
            total += subtotal;
        }

        venta.setDetalles(detalles);
        venta.setTotal(total);

        VentaEntity guardada = ventaRepository.saveAndFlush(venta);
        return convertirRespuesta(guardada);
    }

    @Transactional
    public List<CompraResponse> obtenerComprasCliente(String username) {
        return ventaRepository.findByClienteEmailOrderByFechaDesc(username)
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    private CompraResponse convertirRespuesta(VentaEntity venta) {
        CompraResponse respuesta = new CompraResponse();
        respuesta.setId(venta.getId());
        respuesta.setFecha(venta.getFecha());
        respuesta.setTotal(venta.getTotal());
        respuesta.setEstadoPago(venta.getEstadoPago());

        List<DetalleCompraResponse> detallesRespuesta = venta.getDetalles().stream()
                .map(detalle -> {
                    DetalleCompraResponse respuestaDetalle = new DetalleCompraResponse();
                    respuestaDetalle.setId(detalle.getId());
                    respuestaDetalle.setCantidad(detalle.getCantidad());
                    respuestaDetalle.setPrecioUnitario(detalle.getPrecioUnitario());
                    respuestaDetalle.setSubtotal(detalle.getSubtotal());
                    if (detalle.getProducto() != null) {
                        respuestaDetalle.setProductoId(detalle.getProducto().getId());
                        respuestaDetalle.setProductoNombre(detalle.getProducto().getNombre());
                    }
                    return respuestaDetalle;
                })
                .toList();

        respuesta.setDetalles(detallesRespuesta);
        return respuesta;
    }
}
