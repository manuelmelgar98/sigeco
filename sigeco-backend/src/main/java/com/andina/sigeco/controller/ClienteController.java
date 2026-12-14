package com.andina.sigeco.controller;

import com.andina.sigeco.model.Cliente;
import com.andina.sigeco.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @GetMapping
    public Page<Cliente> listar(@RequestParam(defaultValue = "0") int pagina,
                                @RequestParam(defaultValue = "10") int tamanio) {
        return clienteService.listar(pagina, tamanio);
    }

    @GetMapping("/buscar")
    public List<Cliente> buscar(@RequestParam(required = false) String q) {
        System.out.println("Buscando clientes: " + q);
        return clienteService.buscar(q);
    }

    @GetMapping("/{id}")
    public Cliente obtener(@PathVariable Long id) {
        return clienteService.obtener(id);
    }

    @PostMapping
    public Cliente crear(@RequestBody Cliente cliente) {
        return clienteService.guardar(cliente);
    }

    @PutMapping("/{id}")
    public Cliente actualizar(@PathVariable Long id, @RequestBody Cliente cliente) {
        cliente.setId(id);
        return clienteService.guardar(cliente);
    }
}
