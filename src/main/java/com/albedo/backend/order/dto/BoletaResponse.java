package com.albedo.backend.order.dto;

import com.albedo.backend.order.entity.Boleta;
import com.albedo.backend.order.entity.DetalleBoleta;
import com.albedo.backend.order.entity.Entrega;
import com.albedo.backend.user.entity.Usuario;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BoletaResponse(
        Long id,
        String numeroOrden,
        Instant fecha,
        String estado,
        BigDecimal total,
        Cliente cliente,
        EntregaDto entrega,
        List<Detalle> productos
) {
    public record Cliente(String run, String nombre, String apellidos, String correo) { }

    public record EntregaDto(String metodo, String nombre, String apellidos, String correo, String telefono,
                             String region, String comuna, String calle, String numero, String unidad) { }

    public record Detalle(String id, String nombre, String color, int cantidad,
                          BigDecimal precio, BigDecimal subtotal) { }

    public static BoletaResponse from(Boleta boleta) {
        Usuario u = boleta.getUsuario();
        Entrega e = boleta.getEntrega();
        return new BoletaResponse(
                boleta.getId(),
                "ORD-%04d".formatted(boleta.getId()),
                boleta.getFecha(),
                boleta.getEstado().getEtiqueta(),
                boleta.getTotal(),
                new Cliente(u.getRun(), u.getNombre(), u.getApellidos(), u.getCorreo()),
                new EntregaDto(e.getMetodo(), e.getNombre(), e.getApellidos(), e.getCorreo(), e.getTelefono(),
                        e.getRegion(), e.getComuna(), e.getCalle(), e.getNumero(), e.getUnidad()),
                boleta.getDetalles().stream().map(BoletaResponse::detalle).toList());
    }

    private static Detalle detalle(DetalleBoleta d) {
        return new Detalle(d.getProductoIdPublico(), d.getNombreProducto(), d.getColor(), d.getCantidad(),
                d.getPrecioUnitario(), d.getSubtotal());
    }
}
