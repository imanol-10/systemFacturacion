package com.unam.facturacion.controlador;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.unam.facturacion.modelo.Cliente;
import com.unam.facturacion.servicio.ClienteService;
import java.util.List;

/**
 * Tarea T-17: API REST para el ABM de Clientes (HU-01).
 */
@RestController
@RequestMapping("/api/clientes") // URL base para todo lo de clientes
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    // --- ALTA (Create) ---
    // URL: POST http://localhost:8081/api/clientes
    @PostMapping
    public ResponseEntity<Cliente> crearCliente(@RequestBody Cliente cliente) {
        Cliente nuevoCliente = clienteService.crearCliente(cliente);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoCliente);
    }

    // --- CONSULTA (Read) ---
    // URL: GET http://localhost:8081/api/clientes
    @GetMapping
    public ResponseEntity<List<Cliente>> obtenerTodos() {
        List<Cliente> clientes = clienteService.obtenerTodosLosClientes();
        return ResponseEntity.ok(clientes);
    }

    // URL: GET http://localhost:8081/api/clientes/20-12345678-9
    @GetMapping("/{cuit}")
    public ResponseEntity<Cliente> obtenerPorCuit(@PathVariable String cuit) {
        return clienteService.obtenerClientePorCuit(cuit)
                .map(ResponseEntity::ok) // Si lo encuentra, devuelve 200 OK
                .orElse(ResponseEntity.notFound().build()); // Si no, devuelve 404 Not Found
    }

    // --- MODIFICACIÓN (Update) ---
    // URL: PUT http://localhost:8081/api/clientes/20-12345678-9
    @PutMapping("/{cuit}")
    public ResponseEntity<Cliente> actualizarCliente(@PathVariable String cuit, @RequestBody Cliente cliente) {
        Cliente clienteActualizado = clienteService.actualizarCliente(cuit, cliente);
        return ResponseEntity.ok(clienteActualizado);
    }

    // --- BAJA (Delete) ---
    // URL: DELETE http://localhost:8081/api/clientes/20-12345678-9
    @DeleteMapping("/{cuit}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable String cuit) {
        clienteService.eliminarCliente(cuit);
        return ResponseEntity.noContent().build(); // Devuelve 204 No Content
    }
}