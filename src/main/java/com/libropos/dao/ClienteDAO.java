package com.libropos.dao;

import com.libropos.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public int registrarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO cliente (nombre, telefono, correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre().trim());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getEmail());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    cliente.setId(idGenerado);
                    return idGenerado;
                }
            }
        }
        throw new SQLException("No se pudo registrar el cliente.");
    }

    public Cliente buscarPorId(int idCliente) throws SQLException {
        String sql = "SELECT id, nombre, telefono, correo FROM cliente WHERE id = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente c = new Cliente();
                    c.setId(rs.getInt("id"));
                    c.setNombre(rs.getString("nombre"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setEmail(rs.getString("correo"));
                    c.setActivo(true);
                    return c;
                }
            }
        }
        return null;
    }

    public List<Cliente> listarActivos() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT id, nombre, telefono, correo FROM cliente ORDER BY nombre";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                c.setTelefono(rs.getString("telefono"));
                c.setEmail(rs.getString("correo"));
                c.setActivo(true);
                clientes.add(c);
            }
        }
        return clientes;
    }
}


