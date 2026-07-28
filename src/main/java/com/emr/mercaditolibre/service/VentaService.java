package com.emr.mercaditolibre.service;

import java.util.List;
import java.util.Set;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emr.mercaditolibre.dto.AdminDetalleVentaResponse;
import com.emr.mercaditolibre.dto.AdminVentaResponse;
import com.emr.mercaditolibre.modelo.DetalleVentaEntity;
import com.emr.mercaditolibre.modelo.ProductoEntity;
import com.emr.mercaditolibre.modelo.VentaEntity;
import com.emr.mercaditolibre.repository.ProductoRepository;
import com.emr.mercaditolibre.repository.VentaRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VentaService {
    private static final Set<String> ESTADOS_PERMITIDOS =
            Set.of("PENDIENTE", "PAGADO", "CANCELADO");

    private final VentaRepository repository;
    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<VentaEntity> obtenerTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<AdminVentaResponse> obtenerVentasAdmin() {
        return repository.findAllByOrderByFechaDesc()
                .stream()
                .map(this::convertirAdminResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VentaEntity ObtenerPorId(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new RuntimeException("Venta no encontrada " + id));
    }

    @Transactional
    public VentaEntity guardarVenta(VentaEntity venta) {
        return repository.save(venta);
    }

    @Transactional
    public void eliminarVenta(Long id) {
        VentaEntity venta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("No se puede eliminar"));
        if (!"CANCELADO".equalsIgnoreCase(venta.getEstadoPago())) {
            devolverStock(venta);
        }
        repository.delete(venta);
    }

    @Transactional
    public VentaEntity actualizarVenta(Long id, VentaEntity detalleVentaEntity) {
        VentaEntity ventaExistente = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no existente"));

        BeanUtils.copyProperties(detalleVentaEntity, ventaExistente, "id");
        return repository.save(ventaExistente);
    }

    @Transactional(readOnly = true)
    public VentaEntity obtenerVentaCliente(Long id, String username) {
        VentaEntity venta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada " + id));
        if (venta.getCliente() == null || !username.equalsIgnoreCase(venta.getCliente().getEmail())) {
            throw new IllegalArgumentException("No tienes acceso a esta venta.");
        }
        return venta;
    }

    @Transactional
    public VentaEntity confirmarPago(Long id) {
        VentaEntity venta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada " + id));
        if ("CANCELADO".equalsIgnoreCase(venta.getEstadoPago())) {
            throw new IllegalArgumentException("No se puede pagar una venta cancelada.");
        }
        venta.setEstadoPago("PAGADO");
        return repository.save(venta);
    }

    @Transactional
    public void cancelarVentaCliente(Long id, String username) {
        VentaEntity venta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada " + id));
        if (venta.getCliente() == null || !username.equalsIgnoreCase(venta.getCliente().getEmail())) {
            throw new IllegalArgumentException("No tienes acceso a esta venta.");
        }
        if ("PAGADO".equalsIgnoreCase(venta.getEstadoPago())) {
            throw new IllegalArgumentException("Una compra pagada no puede cancelarse desde el perfil del cliente.");
        }
        if (!"CANCELADO".equalsIgnoreCase(venta.getEstadoPago())) {
            devolverStock(venta);
            venta.setEstadoPago("CANCELADO");
            repository.save(venta);
        }
    }

    @Transactional
    public AdminVentaResponse actualizarEstado(Long id, String estadoPago) {
        if (estadoPago == null || estadoPago.isBlank()) {
            throw new IllegalArgumentException("Debes seleccionar un estado.");
        }

        String estadoNormalizado = estadoPago.trim().toUpperCase();
        if (!ESTADOS_PERMITIDOS.contains(estadoNormalizado)) {
            throw new IllegalArgumentException(
                    "Estado inválido. Usa PENDIENTE, PAGADO o CANCELADO.");
        }

        VentaEntity venta = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada " + id));
        String estadoAnterior = venta.getEstadoPago() == null
                ? "PENDIENTE"
                : venta.getEstadoPago().trim().toUpperCase();

        if (estadoAnterior.equals(estadoNormalizado)) {
            return convertirAdminResponse(venta);
        }

        if ("CANCELADO".equals(estadoNormalizado)) {
            devolverStock(venta);
        } else if ("CANCELADO".equals(estadoAnterior)) {
            descontarStock(venta);
        }

        venta.setEstadoPago(estadoNormalizado);
        return convertirAdminResponse(repository.save(venta));
    }

    private void devolverStock(VentaEntity venta) {
        if (venta.getDetalles() == null) return;
        for (DetalleVentaEntity detalle : venta.getDetalles()) {
            ProductoEntity producto = detalle.getProducto();
            if (producto == null || detalle.getCantidad() == null) continue;
            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            producto.setStock(stockActual + detalle.getCantidad());
            productoRepository.save(producto);
        }
    }

    private void descontarStock(VentaEntity venta) {
        if (venta.getDetalles() == null) return;
        for (DetalleVentaEntity detalle : venta.getDetalles()) {
            ProductoEntity producto = detalle.getProducto();
            if (producto == null || detalle.getCantidad() == null) continue;
            int stockActual = producto.getStock() == null ? 0 : producto.getStock();
            if (stockActual < detalle.getCantidad()) {
                throw new IllegalArgumentException(
                        "No hay stock suficiente para reactivar la venta del producto "
                                + producto.getNombre() + ".");
            }
            producto.setStock(stockActual - detalle.getCantidad());
            productoRepository.save(producto);
        }
    }

    private AdminVentaResponse convertirAdminResponse(VentaEntity venta) {
        AdminVentaResponse respuesta = new AdminVentaResponse();
        respuesta.setId(venta.getId());
        respuesta.setFecha(venta.getFecha());
        respuesta.setTotal(venta.getTotal());
        respuesta.setEstadoPago(venta.getEstadoPago());

        if (venta.getCliente() != null) {
            respuesta.setClienteId(venta.getCliente().getId());
            respuesta.setClienteNombre(venta.getCliente().getNombre());
            respuesta.setClienteEmail(venta.getCliente().getEmail());
        }

        List<AdminDetalleVentaResponse> detalles = venta.getDetalles() == null
                ? List.of()
                : venta.getDetalles().stream().map(this::convertirDetalle).toList();
        respuesta.setDetalles(detalles);
        return respuesta;
    }

    private AdminDetalleVentaResponse convertirDetalle(DetalleVentaEntity detalle) {
        AdminDetalleVentaResponse respuesta = new AdminDetalleVentaResponse();
        respuesta.setId(detalle.getId());
        respuesta.setCantidad(detalle.getCantidad());
        respuesta.setPrecioUnitario(detalle.getPrecioUnitario());
        respuesta.setSubtotal(detalle.getSubtotal());

        if (detalle.getProducto() != null) {
            respuesta.setProductoId(detalle.getProducto().getId());
            respuesta.setProductoNombre(detalle.getProducto().getNombre());
        }
        return respuesta;
    }
}
