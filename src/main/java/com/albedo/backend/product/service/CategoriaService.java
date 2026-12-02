package com.albedo.backend.product.service;

import com.albedo.backend.product.entity.Categoria;
import com.albedo.backend.product.repository.CategoriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<String> listarNombres() {
        return repository.findAllByOrderByNombreAsc().stream().map(Categoria::getNombre).toList();
    }

    /**
     * Devuelve la categoría con ese nombre o la crea si es nueva.
     * Así el administrador puede crear un producto en una categoría que aún no existe.
     */
    @Transactional
    public Categoria obtenerOCrear(String nombre) {
        String limpio = nombre.trim();
        return repository.findByNombreIgnoreCase(limpio)
                .orElseGet(() -> repository.save(new Categoria(limpio)));
    }
}
