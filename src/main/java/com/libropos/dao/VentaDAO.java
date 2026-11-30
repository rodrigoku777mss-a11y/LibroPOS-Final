package com.libropos.dao;

import com.libropos.modelo.DetalleVenta;
import com.libropos.modelo.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;

public class VentaDAO {

    public int registrarVenta(Venta venta, List<DetalleVenta> detalles) throws SQLException {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("La venta debe contener al menos un libro.");
        }

        String sqlVenta = "INSERT INTO venta (id_usuario, id_cliente, fecha, subtotal, descuento, iva, total, metodo_pago, estado) " +
                          "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlValidarStock = "SELECT existencia, titulo FROM libro WHERE isbn = ? AND activo = 1";
        String sqlDetalle = "INSERT INTO detalle_venta (id_venta, isbn, cantidad, precio_unitario, cantidad_devuelta) " +
                            "VALUES (?, ?, ?, ?, 0)";
        String sqlDescontarStock = "UPDATE libro SET existencia = existencia - ? WHERE isbn = ?";

        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            int idVentaGenerado;
            try (PreparedStatement psVenta = conn.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS)) {
                psVenta.setInt(1, venta.getIdUsuario());
                if (venta.getIdCliente() != null) {
                    psVenta.setInt(2, venta.getIdCliente());
                } else {
                    psVenta.setNull(2, Types.INTEGER);
                }
                psVenta.setTimestamp(3, new Timestamp(venta.getFecha().getTime()));
                psVenta.setDouble(4, venta.getSubtotal());
                psVenta.setDouble(5, venta.getDescuento());
                psVenta.setDouble(6, venta.getIva());
                psVenta.setDouble(7, venta.getTotal());
                psVenta.setString(8, venta.getMetodoPago());
                psVenta.setString(9, venta.getEstado());

                psVenta.executeUpdate();

                try (ResultSet keys = psVenta.getGeneratedKeys()) {
                    if (keys.next()) {
                        idVentaGenerado = keys.getInt(1);
                        venta.setId(idVentaGenerado);
                    } else {
                        throw new SQLException("No se pudo obtener el ID generado de la venta.");
                    }
                }
            }

            try (PreparedStatement psValidar = conn.prepareStatement(sqlValidarStock);
                 PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
                 PreparedStatement psStock = conn.prepareStatement(sqlDescontarStock)) {

                for (DetalleVenta item : detalles) {
                    psValidar.setString(1, item.getIsbn());
                    try (ResultSet rs = psValidar.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Libro no encontrado: " + item.getIsbn());
                        }
                        int existenciaActual = rs.getInt("existencia");
                        String titulo = rs.getString("titulo");
                        if (existenciaActual < item.getCantidad()) {
                            throw new SQLException("Stock insuficiente para '" + titulo +
                                                 "' (disponible: " + existenciaActual +
                                                 ", solicitado: " + item.getCantidad() + ")");
                        }
                    }

                    psDetalle.setInt(1, idVentaGenerado);
                    psDetalle.setString(2, item.getIsbn());
                    psDetalle.setInt(3, item.getCantidad());
                    psDetalle.setDouble(4, item.getPrecioUnitario());
                    psDetalle.executeUpdate();

                    psStock.setInt(1, item.getCantidad());
                    psStock.setString(2, item.getIsbn());
                    psStock.executeUpdate();
                }
            }

            conn.commit();
            return idVentaGenerado;

        } catch (SQLException | IllegalArgumentException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}