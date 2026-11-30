package com.libropos.servicio;

import com.libropos.dao.ClienteDAO;
import com.libropos.dao.ConexionBD;
import com.libropos.modelo.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ClienteServicio {

    private final ClienteDAO clienteDAO;

    public ClienteServicio() {
        this.clienteDAO = new ClienteDAO();
    }

    public int registrarCliente(Cliente cliente) throws SQLException {
        if (cliente == null) {
            throw new IllegalArgumentException("Los datos del cliente no pueden ser nulos.");
        }
        if (cliente.getNombre() == null || cliente.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }

        String correoLimpio = (cliente.getEmail() == null) ? null : cliente.getEmail().trim();
        if (correoLimpio != null && !correoLimpio.isEmpty()) {
            if (!correoLimpio.contains("@") || !correoLimpio.contains(".")) {
                throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
            }
            if (existeCorreo(correoLimpio)) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con el correo '" + correoLimpio + "'.");
            }
        }

        String telefonoLimpio = (cliente.getTelefono() == null) ? null : cliente.getTelefono().trim();

        cliente.setNombre(cliente.getNombre().trim());
        cliente.setTelefono(telefonoLimpio);
        cliente.setEmail(correoLimpio);
        cliente.setActivo(true);

        return clienteDAO.registrarCliente(cliente);
    }

    public Cliente buscarPorId(int idCliente) throws SQLException {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("El ID del cliente debe ser mayor a 0.");
        }
        return clienteDAO.buscarPorId(idCliente);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteDAO.listarActivos();
    }

    public boolean existeCorreo(String correo) throws SQLException {
        if (correo == null || correo.trim().isEmpty()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM cliente WHERE correo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, correo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
