package com.libreria.ventas.controller;

import com.libreria.ventas.client.ClienteClient;
import com.libreria.ventas.dto.ClienteDTO;
import com.libreria.ventas.model.Venta;
import com.libreria.ventas.service.VentaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.libreria.ventas.client.ProductoClient;
import com.libreria.ventas.dto.ProductoDTO;

@RestController
@RequestMapping("/ventas")
public class VentaController {

    private final VentaService ventaService;
    private final ClienteClient clienteClient;
    private final ProductoClient productoClient;

    public VentaController(VentaService ventaService, ClienteClient clienteClient, ProductoClient productoClient) {
        this.ventaService = ventaService;
        this.clienteClient = clienteClient;
        this.productoClient = productoClient;
    }

    @GetMapping
    public ResponseEntity<List<Venta>> listarVentas() {
        return ResponseEntity.ok(ventaService.listarVentas());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<Venta> obtenerVenta(@PathVariable Long id) {
        return ResponseEntity.ok(ventaService.obtenerVenta(id));
    }

    @PostMapping
    public ResponseEntity<Venta> crearVenta(@RequestBody Venta venta) {
        Venta nuevaVenta = ventaService.crearVenta(venta);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaVenta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarVenta(@PathVariable Long id) {
        ventaService.eliminarVenta(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<ClienteDTO> obtenerClienteDesdeVentas(@PathVariable Long clienteId) {
        return ResponseEntity.ok(clienteClient.obtenerCliente(clienteId));
    }

    @GetMapping("/producto/{productoId}")
    public ResponseEntity<ProductoDTO> obtenerProductoDesdeVentas(@PathVariable Long productoId) {
        return ResponseEntity.ok(productoClient.obtenerProducto(productoId));
    }
}