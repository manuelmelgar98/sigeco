package com.andina.sigeco.service;

import com.andina.sigeco.model.Producto;
import com.andina.sigeco.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    public Producto obtener(Long id) {
        return productoRepository.findById(id).get();
    }

    public Producto guardar(Producto producto) {
        if (producto.getId() == null) {
            producto.setActivo(true);
        }
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        Producto p = obtener(id);
        p.setActivo(false);
        productoRepository.save(p);
    }
}
