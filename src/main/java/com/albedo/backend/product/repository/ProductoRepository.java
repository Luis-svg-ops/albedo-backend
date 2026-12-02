package com.albedo.backend.product.repository;

import com.albedo.backend.product.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByIdPublico(String idPublico);

    boolean existsByIdPublico(String idPublico);

    List<Producto> findAllByStockIsNull();
}
