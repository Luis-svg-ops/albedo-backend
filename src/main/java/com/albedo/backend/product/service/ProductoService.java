package com.albedo.backend.product.service;

import com.albedo.backend.product.dto.ProductoCreateRequest;
import com.albedo.backend.product.dto.ProductoPatchRequest;
import com.albedo.backend.product.dto.ProductoResponse;
import com.albedo.backend.product.entity.Producto;
import com.albedo.backend.product.exception.ProductoDuplicadoException;
import com.albedo.backend.product.exception.ProductoInvalidoException;
import com.albedo.backend.product.exception.ProductoNoEncontradoException;
import com.albedo.backend.product.mapper.ProductoMapper;
import com.albedo.backend.product.repository.ProductoRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductoService {

    private final ProductoRepository repository;
    private final ProductoMapper mapper;

    public ProductoService(ProductoRepository repository, ProductoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtener(String id) {
        return mapper.toResponse(buscarPorIdPublico(id));
    }

    public ProductoResponse crear(ProductoCreateRequest request) {
        Producto producto = mapper.toEntity(request);
        if (repository.existsByIdPublico(producto.getIdPublico())) {
            throw new ProductoDuplicadoException(producto.getIdPublico());
        }

        try {
            return mapper.toResponse(repository.saveAndFlush(producto));
        } catch (DataIntegrityViolationException exception) {
            if (esIdPublicoDuplicado(exception)) {
                throw new ProductoDuplicadoException(producto.getIdPublico());
            }
            throw exception;
        }
    }

    public ProductoResponse actualizarParcial(String id, ProductoPatchRequest patch) {
        Producto producto = buscarPorIdPublico(id);
        mapper.applyPatch(producto, patch);
        return mapper.toResponse(repository.saveAndFlush(producto));
    }

    public void eliminar(String id) {
        repository.delete(buscarPorIdPublico(id));
        repository.flush();
    }

    private Producto buscarPorIdPublico(String id) {
        if (id == null || id.isBlank()) {
            throw new ProductoInvalidoException("El identificador público es obligatorio.");
        }
        return repository.findByIdPublico(id)
                .orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    private boolean esIdPublicoDuplicado(DataIntegrityViolationException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation) {
                return "uk_productos_id_publico".equalsIgnoreCase(violation.getConstraintName());
            }
            cause = cause.getCause();
        }
        return false;
    }
}
