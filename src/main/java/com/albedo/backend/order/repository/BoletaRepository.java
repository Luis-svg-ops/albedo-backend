package com.albedo.backend.order.repository;

import com.albedo.backend.order.entity.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {
    List<Boleta> findAllByUsuarioCorreoIgnoreCaseOrderByFechaDesc(String correo);
    List<Boleta> findAllByOrderByFechaDesc();
}
