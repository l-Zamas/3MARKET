package com.unipacifico._3market.service;

import com.unipacifico._3market.dto.CartReportDto;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Compila (una sola vez, en caché) la plantilla ReporteFacturas.jrxml y
 * genera el PDF que dispara el botón "Imprimir factura" del carrito.
 *
 * Recibe el CartReportDto ya armado (usuario + productos enumerados +
 * total, todo formateado como texto) y lo entrega a JasperReports:
 * los datos de cabecera/cliente/total van como parámetros ($P{...}) y los
 * productos van como datasource de la tabla ($P{itemsDataSource}), porque
 * así quedó reestructurada la plantilla (ver comentario en el .jrxml).
 */
@Service
public class JasperReportService {

    private static final String CART_TEMPLATE = "reports/ReporteFacturas.jrxml";

    private volatile JasperReport cartReportTemplate;

    public byte[] generateCartPdf(CartReportDto reportDto) {
        try {
            JasperReport jasperReport = getCartReportTemplate();

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("cliente", reportDto.getCliente());
            parametros.put("identificacion", reportDto.getIdentificacion());
            parametros.put("telefono", reportDto.getTelefono());
            parametros.put("direccion", reportDto.getDireccion());
            parametros.put("email", reportDto.getEmail());
            parametros.put("numeroFactura", reportDto.getNumeroFactura());
            parametros.put("fechaEmision", reportDto.getFechaEmision());
            parametros.put("descuentoAplicado", reportDto.getDescuentoAplicado());
            parametros.put("totalAPagar", reportDto.getTotalAPagar());
            parametros.put("itemsDataSource", new JRBeanCollectionDataSource(reportDto.getItems()));

            // El reporte principal ya no tiene fields propios (todo se movió a
            // parámetros), así que solo necesita una fuente vacía de 1 registro
            // para que Jasper recorra title/pageHeader/summary una sola vez.
            JasperPrint jasperPrint = JasperFillManager.fillReport(
                jasperReport, parametros, new JREmptyDataSource());
            return JasperExportManager.exportReportToPdf(jasperPrint);
        } catch (JRException e) {
            throw new RuntimeException("No se pudo generar el PDF de la factura", e);
        }
    }

    private JasperReport getCartReportTemplate() throws JRException {
        JasperReport report = cartReportTemplate;
        if (report == null) {
            synchronized (this) {
                report = cartReportTemplate;
                if (report == null) {
                    try (InputStream jrxml = new ClassPathResource(CART_TEMPLATE).getInputStream()) {
                        report = JasperCompileManager.compileReport(jrxml);
                        cartReportTemplate = report;
                    } catch (IOException e) {
                        throw new RuntimeException("No se encontró la plantilla " + CART_TEMPLATE, e);
                    }
                }
            }
        }
        return report;
    }
}
