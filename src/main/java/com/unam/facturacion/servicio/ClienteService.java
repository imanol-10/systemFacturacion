package com.unam.facturacion.servicio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.unam.facturacion.modelo.Cliente;
import com.unam.facturacion.repositorio.ClienteRepository;
import java.util.List;
import java.util.Optional;

/**
 * Tarea T-06: Lógica de negocio para el ABM de Clientes.
 */
@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    // --- ALTA (Create) ---
    public Cliente crearCliente(Cliente cliente) {
        // Opcional: Validar si el CUIT ya existe
        if (clienteRepository.existsById(cliente.getCuit())) {
            throw new RuntimeException("Error: El CUIT ya está registrado.");
        }
        return clienteRepository.save(cliente);
    }

    // --- CONSULTA (Read) ---
    public Optional<Cliente> obtenerClientePorCuit(String cuit) {
        return clienteRepository.findById(cuit);
    }

    public List<Cliente> obtenerTodosLosClientes() {
        return clienteRepository.findAll();
    }

    // --- MODIFICACIÓN (Update) ---
    public Cliente actualizarCliente(String cuit, Cliente clienteActualizado) {
        // 1. Verificar si el cliente existe
        Cliente clienteExistente = clienteRepository.findById(cuit)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // 2. Actualizar los campos
        clienteExistente.setRazonSocial(clienteActualizado.getRazonSocial());
        clienteExistente.setCondicionFiscal(clienteActualizado.getCondicionFiscal());
        
        // 3. Guardar los cambios
        return clienteRepository.save(clienteExistente);
    }

    // --- BAJA (Delete) ---
    public void eliminarCliente(String cuit) {
        if (!clienteRepository.existsById(cuit)) {
            throw new RuntimeException("Cliente no encontrado");
        }
        // Aquí deberíamos verificar si el cliente tiene cuentas/facturas
        // antes de borrarlo. Por ahora (Iteración 1), lo borramos.
        clienteRepository.deleteById(cuit);
    }
}
