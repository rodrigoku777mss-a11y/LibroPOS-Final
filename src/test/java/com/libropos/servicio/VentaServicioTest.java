package com.libropos.servicio;

import com.libropos.controlador.VentaControlador;
import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Venta;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VentaServicioTest {

    private VentaServicio ventaServicio;
    private VentaControlador ventaControlador;
    private Venta venta;
    private List<DetalleVenta> detalles;

    @BeforeEach
    void setUp() {
        ventaServicio = new VentaServicio();
        ventaControlador = new VentaControlador();
        venta = new Venta();
        detalles = new ArrayList<>();

        DetalleVenta item1 = new DetalleVenta();
        item1.setIsbn("9786070750011");
        item1.setTituloLibro("Cien años de soledad");
        item1.setCantidad(2);
        item1.setPrecioUnitario(320.00);

        DetalleVenta item2 = new DetalleVenta();
        item2.setIsbn("9786073193214");
        item2.setTituloLibro("El principito");
        item2.setCantidad(1);
        item2.setPrecioUnitario(180.00);

        detalles.add(item1);
        detalles.add(item2);
    }

    @Test
    void calcularTotalesSinDescuentoAplicaIvaDieciseisPorCiento() {
        // Subtotal esperado: (2 * 320) + (1 * 180) = 820.00
        // IVA 16%: 131.20 -> Total: 951.20
        ventaServicio.calcularTotales(venta, detalles, 0.0);

        assertEquals(820.00, venta.getSubtotal(), 0.01);
        assertEquals(0.00, venta.getDescuento(), 0.01);
        assertEquals(131.20, venta.getIva(), 0.01);
        assertEquals(951.20, venta.getTotal(), 0.01);
    }

    @Test
    void calcularTotalesConDescuentoCalculaBaseImponibleCorrecta() {
        // Subtotal: 820.00, Descuento: 120.00 -> Base: 700.00
        // IVA 16% sobre 700: 112.00 -> Total: 812.00
        ventaServicio.calcularTotales(venta, detalles, 120.0);

        assertEquals(820.00, venta.getSubtotal(), 0.01);
        assertEquals(120.00, venta.getDescuento(), 0.01);
        assertEquals(112.00, venta.getIva(), 0.01);
        assertEquals(812.00, venta.getTotal(), 0.01);
    }

    @Test
    void calcularTotalesLimitaDescuentoAlSubtotal() {
        ventaServicio.calcularTotales(venta, detalles, 1500.0);

        assertEquals(820.00, venta.getSubtotal(), 0.01);
        assertEquals(820.00, venta.getDescuento(), 0.01);
        assertEquals(0.00, venta.getIva(), 0.01);
        assertEquals(0.00, venta.getTotal(), 0.01);
    }

    @Test
    void calcularTotalesConDescuentoNegativoLanzaExcepcion() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ventaServicio.calcularTotales(venta, detalles, -10.0)
        );
    }

    @Test
    void calcularTotalesConListaVaciaLanzaExcepcion() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ventaServicio.calcularTotales(venta, Collections.emptyList(), 0.0)
        );
    }

    @Test
    void calcularTotalesConCantidadCeroLanzaExcepcion() {
        detalles.get(0).setCantidad(0);

        assertThrows(
            IllegalArgumentException.class,
            () -> ventaServicio.calcularTotales(venta, detalles, 0.0)
        );
    }

    @Test
    void calcularResumenConCarritoVacioLanzaExcepcion() {
        assertThrows(
            IllegalArgumentException.class,
            () -> ventaControlador.calcularResumen(0.0, null, 1, "EFECTIVO")
        );
    }
}

