package com.libropos.controlador;

import com.libropos.modelo.Cliente;
import com.libropos.servicio.ClienteServicio;
import java.sql.SQLException;
import java.util.List;

public class ClienteControlador {

    private final ClienteServicio clienteServicio;

    public ClienteControlador() {
        this.clienteServicio = new ClienteServicio();
    }

    public int registrarCliente(String nombre, String telefono, String email) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setNombre(nombre);
        cliente.setTelefono(telefono);
        cliente.setEmail(email);
        cliente.setActivo(true);
        return clienteServicio.registrarCliente(cliente);
    }

    public Cliente buscarPorId(int idCliente) throws SQLException {
        return clienteServicio.buscarPorId(idCliente);
    }

    public List<Cliente> listarClientes() throws SQLException {
        return clienteServicio.listarClientes();
    }
}

