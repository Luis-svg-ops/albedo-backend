package com.albedo.backend.product.repository;

import com.albedo.backend.product.entity.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByIdPublico(String idPublico);

    boolean existsByIdPublico(String idPublico);

    List<Producto> findAllByStockIsNull();

    /**
     * Lee el producto bloqueando su fila hasta que termine la transacción.
     * Evita que dos compras simultáneas descuenten el mismo stock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.idPublico = :idPublico")
    Optional<Producto> findByIdPublicoParaCompra(@Param("idPublico") String idPublico);
}
