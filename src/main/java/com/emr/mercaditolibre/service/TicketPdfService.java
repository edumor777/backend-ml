package com.emr.mercaditolibre.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.emr.mercaditolibre.modelo.DetalleVentaEntity;
import com.emr.mercaditolibre.modelo.VentaEntity;
import com.emr.mercaditolibre.repository.VentaRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketPdfService {

    private static final Color AZUL_PRINCIPAL = new Color(37, 99, 235);
    private static final Color AZUL_OSCURO = new Color(30, 58, 138);
    private static final Color AZUL_CLARO = new Color(239, 246, 255);
    private static final Color GRIS = new Color(71, 85, 105);

    private final VentaRepository ventaRepository;

    @Transactional(readOnly = true)
    public byte[] generarTicket(Long ventaId, Authentication authentication) {
        VentaEntity venta = ventaRepository.findById(ventaId)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada " + ventaId));

        validarAcceso(venta, authentication);

        if (!"PAGADO".equalsIgnoreCase(venta.getEstadoPago())) {
            throw new IllegalArgumentException(
                    "El ticket solo puede descargarse cuando la venta está PAGADA.");
        }

        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Document documento = new Document(PageSize.A4, 42, 42, 42, 42);
            PdfWriter.getInstance(documento, salida);
            documento.open();

            agregarEncabezado(documento, venta);
            agregarDatosCliente(documento, venta);
            agregarDetalleProductos(documento, venta);
            agregarTotales(documento, venta);
            agregarPie(documento);

            documento.close();
            return salida.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible generar el ticket PDF.", e);
        }
    }

    private void validarAcceso(VentaEntity venta, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Debes iniciar sesión para descargar el ticket.");
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (esAdmin) {
            return;
        }

        String usuario = authentication.getName();
        if (venta.getCliente() == null
                || venta.getCliente().getEmail() == null
                || !venta.getCliente().getEmail().equalsIgnoreCase(usuario)) {
            throw new IllegalArgumentException("No tienes acceso al ticket de esta venta.");
        }
    }

    private void agregarEncabezado(Document documento, VentaEntity venta) throws Exception {
        PdfPTable encabezado = new PdfPTable(new float[] { 3.2f, 1.4f });
        encabezado.setWidthPercentage(100);
        encabezado.setSpacingAfter(18);

        PdfPCell marca = celdaSinBorde();
        Paragraph nombre = new Paragraph("MERCADITO LIBRE",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, AZUL_OSCURO));
        marca.addElement(nombre);
        marca.addElement(new Paragraph("Comprobante de compra",
                FontFactory.getFont(FontFactory.HELVETICA, 10, GRIS)));
        encabezado.addCell(marca);

        PdfPCell folio = celdaSinBorde();
        folio.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph ticket = new Paragraph("TICKET #" + venta.getId(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.WHITE));
        ticket.setAlignment(Element.ALIGN_CENTER);
        folio.setBackgroundColor(AZUL_PRINCIPAL);
        folio.setPadding(12);
        folio.addElement(ticket);
        encabezado.addCell(folio);

        documento.add(encabezado);
    }

    private void agregarDatosCliente(Document documento, VentaEntity venta) throws Exception {
        PdfPTable datos = new PdfPTable(2);
        datos.setWidthPercentage(100);
        datos.setSpacingAfter(18);

        String nombre = venta.getCliente() != null && venta.getCliente().getNombre() != null
                ? venta.getCliente().getNombre() : "Cliente";
        String email = venta.getCliente() != null && venta.getCliente().getEmail() != null
                ? venta.getCliente().getEmail() : "Sin correo";
        String fecha = venta.getFecha() != null
                ? venta.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "Sin fecha";

        datos.addCell(celdaDato("CLIENTE", nombre + "\n" + email));
        datos.addCell(celdaDato("DATOS DE LA COMPRA",
                "Fecha: " + fecha + "\nEstado: " + textoSeguro(venta.getEstadoPago())));
        documento.add(datos);
    }

    private void agregarDetalleProductos(Document documento, VentaEntity venta) throws Exception {
        Paragraph titulo = new Paragraph("Detalle de productos",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, AZUL_OSCURO));
        titulo.setSpacingAfter(8);
        documento.add(titulo);

        PdfPTable tabla = new PdfPTable(new float[] { 3.8f, 1f, 1.5f, 1.6f });
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        tabla.setSpacingAfter(14);

        tabla.addCell(celdaCabecera("Producto", Element.ALIGN_LEFT));
        tabla.addCell(celdaCabecera("Cant.", Element.ALIGN_CENTER));
        tabla.addCell(celdaCabecera("Precio", Element.ALIGN_RIGHT));
        tabla.addCell(celdaCabecera("Subtotal", Element.ALIGN_RIGHT));

        if (venta.getDetalles() != null) {
            for (DetalleVentaEntity detalle : venta.getDetalles()) {
                String producto = detalle.getProducto() != null
                        ? textoSeguro(detalle.getProducto().getNombre()) : "Producto";
                tabla.addCell(celdaDetalle(producto, Element.ALIGN_LEFT));
                tabla.addCell(celdaDetalle(String.valueOf(detalle.getCantidad()), Element.ALIGN_CENTER));
                tabla.addCell(celdaDetalle(moneda(detalle.getPrecioUnitario()), Element.ALIGN_RIGHT));
                tabla.addCell(celdaDetalle(moneda(detalle.getSubtotal()), Element.ALIGN_RIGHT));
            }
        }

        documento.add(tabla);
    }

    private void agregarTotales(Document documento, VentaEntity venta) throws Exception {
        PdfPTable total = new PdfPTable(new float[] { 3.5f, 1.5f });
        total.setWidthPercentage(48);
        total.setHorizontalAlignment(Element.ALIGN_RIGHT);

        PdfPCell etiqueta = new PdfPCell(new Phrase("TOTAL PAGADO",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE)));
        etiqueta.setBackgroundColor(AZUL_OSCURO);
        etiqueta.setBorder(Rectangle.NO_BORDER);
        etiqueta.setPadding(12);
        total.addCell(etiqueta);

        PdfPCell importe = new PdfPCell(new Phrase(moneda(venta.getTotal()),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.WHITE)));
        importe.setBackgroundColor(AZUL_PRINCIPAL);
        importe.setHorizontalAlignment(Element.ALIGN_RIGHT);
        importe.setBorder(Rectangle.NO_BORDER);
        importe.setPadding(12);
        total.addCell(importe);

        documento.add(total);
    }

    private void agregarPie(Document documento) throws Exception {
        Paragraph gracias = new Paragraph("Gracias por comprar en Mercadito Libre",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, AZUL_OSCURO));
        gracias.setAlignment(Element.ALIGN_CENTER);
        gracias.setSpacingBefore(28);
        documento.add(gracias);

        Paragraph nota = new Paragraph(
                "Este documento es un comprobante digital generado por el sistema.",
                FontFactory.getFont(FontFactory.HELVETICA, 8, GRIS));
        nota.setAlignment(Element.ALIGN_CENTER);
        nota.setSpacingBefore(5);
        documento.add(nota);
    }

    private PdfPCell celdaDato(String titulo, String contenido) {
        PdfPCell celda = new PdfPCell();
        celda.setBackgroundColor(AZUL_CLARO);
        celda.setBorderColor(new Color(191, 219, 254));
        celda.setPadding(12);
        celda.addElement(new Paragraph(titulo,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, AZUL_PRINCIPAL)));
        celda.addElement(new Paragraph(contenido,
                FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY)));
        return celda;
    }

    private PdfPCell celdaCabecera(String texto, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
        celda.setBackgroundColor(AZUL_PRINCIPAL);
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setHorizontalAlignment(alineacion);
        celda.setPadding(9);
        return celda;
    }

    private PdfPCell celdaDetalle(String texto, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto,
                FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY)));
        celda.setBorderColor(new Color(226, 232, 240));
        celda.setHorizontalAlignment(alineacion);
        celda.setPadding(9);
        return celda;
    }

    private PdfPCell celdaSinBorde() {
        PdfPCell celda = new PdfPCell();
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setPadding(0);
        return celda;
    }

    private String moneda(Number valor) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        return formato.format(valor == null ? 0 : valor.doubleValue());
    }

    private String textoSeguro(String texto) {
        return texto == null || texto.isBlank() ? "Sin información" : texto;
    }
}
