package com.libropos.vista;

import com.libropos.dao.ClienteDAO;
import com.libropos.dao.UsuarioDAO;
import com.libropos.modelo.Cliente;
import com.libropos.modelo.Usuario;
import java.sql.SQLException;
import java.util.List;

public class PruebaClientesUsuarios {
    public static void main(String[] args) {
        System.out.println("--- PRUEBA DE REGISTRO Y CONSULTA: USUARIOS Y CLIENTES ---");

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ClienteDAO clienteDAO = new ClienteDAO();

        try {
            // 1. Registrar un usuario de prueba (cajero) con sus credenciales
            Usuario nuevoUsuario = new Usuario("Sofía Méndez", "sofia.m", "1234", "CAJERO", true);
            int idUsuarioCreado = usuarioDAO.registrarUsuario(nuevoUsuario);
            Usuario usuarioBD = usuarioDAO.buscarPorId(idUsuarioCreado);

            System.out.println("\nUsuario guardado -> ID: " + usuarioBD.getId()
                    + " | Nombre: " + usuarioBD.getNombre()
                    + " | Rol: " + usuarioBD.getRol()
                    + " | Activo: " + usuarioBD.isActivo());

            // 2. Registrar un cliente de prueba (usa 'correo' en ClienteDAO)
            Cliente nuevoCliente = new Cliente("Daniela Fernandez", "9991234567", "daniela.fernandez@ejemplo.com", true);
            int idClienteCreado = clienteDAO.registrarCliente(nuevoCliente);
            Cliente clienteBD = clienteDAO.buscarPorId(idClienteCreado);

            System.out.println("Cliente guardado -> ID: " + clienteBD.getId()
                    + " | Nombre: " + clienteBD.getNombre()
                    + " | Teléfono: " + clienteBD.getTelefono()
                    + " | Correo: " + clienteBD.getEmail()
                    + " | Activo: " + clienteBD.isActivo());

            // 3. Listar para confirmar que aparecen en las consultas
            List<Usuario> usuariosActivos = usuarioDAO.listarActivos();
            System.out.println("\nTotal de usuarios activos en BD: " + usuariosActivos.size());

            List<Cliente> clientes = clienteDAO.listarActivos();
            System.out.println("Total de clientes registrados en BD: " + clientes.size());

        } catch (SQLException e) {
            System.err.println("Error en la prueba de usuarios/clientes: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
