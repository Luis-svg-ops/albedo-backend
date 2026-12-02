package com.albedo.backend.order.service;

import com.albedo.backend.order.dto.BoletaResponse;
import com.albedo.backend.order.dto.CheckoutRequest;
import com.albedo.backend.order.dto.EntregaRequest;
import com.albedo.backend.order.dto.ItemRequest;
import com.albedo.backend.order.entity.Boleta;
import com.albedo.backend.order.entity.DetalleBoleta;
import com.albedo.backend.order.entity.Entrega;
import com.albedo.backend.order.entity.EstadoBoleta;
import com.albedo.backend.order.exception.BoletaInvalidaException;
import com.albedo.backend.order.exception.BoletaNoEncontradaException;
import com.albedo.backend.order.exception.StockInsuficienteException;
import com.albedo.backend.order.repository.BoletaRepository;
import com.albedo.backend.product.entity.Producto;
import com.albedo.backend.product.entity.ProductoColor;
import com.albedo.backend.product.repository.ProductoRepository;
import com.albedo.backend.user.entity.Usuario;
import com.albedo.backend.user.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Lógica de compra. El total y el stock se calculan aquí, en el servidor:
 * el frontend solo indica qué productos y cuántas unidades quiere.
 */
@Service
public class BoletaService {

    private final BoletaRepository boletas;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;

    public BoletaService(BoletaRepository boletas, ProductoRepository productos, UsuarioRepository usuarios) {
        this.boletas = boletas;
        this.productos = productos;
        this.usuarios = usuarios;
    }

    @Transactional
    public BoletaResponse crear(String correoCliente, CheckoutRequest request) {
        Usuario cliente = usuarios.findByCorreoIgnoreCase(correoCliente)
                .orElseThrow(() -> new BoletaInvalidaException("El usuario del token ya no existe."));

        Boleta boleta = new Boleta(cliente, entrega(request.entrega()), Instant.now());
        for (ItemRequest item : request.items()) {
            // Bloquea la fila del producto para que dos compras al mismo tiempo no vendan el mismo stock.
            Producto producto = productos.findByIdPublicoParaCompra(item.productoId().trim())
                    .orElseThrow(() -> new BoletaInvalidaException("El producto " + item.productoId() + " no existe."));
            String color = validarColor(producto, item.color());
            descontarStock(producto, item.cantidad());
            boleta.agregarDetalle(new DetalleBoleta(producto, color, item.cantidad()));
        }
        return BoletaResponse.from(boletas.saveAndFlush(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarDelCliente(String correo) {
        return boletas.findAllByUsuarioCorreoIgnoreCaseOrderByFechaDesc(correo).stream()
                .map(BoletaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BoletaResponse> listarTodas() {
        return boletas.findAllByOrderByFechaDesc().stream().map(BoletaResponse::from).toList();
    }

    /** Admin y vendedor ven cualquier boleta; un cliente solo las suyas (si no, responde 404). */
    @Transactional(readOnly = true)
    public BoletaResponse obtener(Long id, String correo, boolean puedeVerTodas) {
        Boleta boleta = boletas.findById(id).orElseThrow(() -> new BoletaNoEncontradaException(id));
        if (!puedeVerTodas && !boleta.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
            throw new BoletaNoEncontradaException(id);
        }
        return BoletaResponse.from(boleta);
    }

    @Transactional
    public BoletaResponse cambiarEstado(Long id, String estado) {
        EstadoBoleta nuevo = EstadoBoleta.desdeTexto(estado)
                .orElseThrow(() -> new BoletaInvalidaException("Estado desconocido: " + estado + "."));
        Boleta boleta = boletas.findById(id).orElseThrow(() -> new BoletaNoEncontradaException(id));
        boleta.setEstado(nuevo);
        return BoletaResponse.from(boletas.saveAndFlush(boleta));
    }

    private void descontarStock(Producto producto, int cantidad) {
        // Un producto sin stock definido (null) no lleva control de inventario.
        if (producto.getStock() == null) return;
        BigDecimal restante = producto.getStock().subtract(BigDecimal.valueOf(cantidad));
        if (restante.signum() < 0) {
            throw new StockInsuficienteException(producto.getNombre());
        }
        producto.setStock(restante);
    }

    private String validarColor(Producto producto, String color) {
        if (color == null || color.isBlank()) {
            return null;
        }
        String limpio = color.trim();
        List<ProductoColor> colores = producto.getColores();
        if (!colores.isEmpty() && colores.stream().noneMatch(c -> c.getNombre().equalsIgnoreCase(limpio))) {
            throw new BoletaInvalidaException("El color " + limpio + " no existe para " + producto.getNombre() + ".");
        }
        return limpio;
    }

    private Entrega entrega(EntregaRequest e) {
        if ("domicilio".equals(e.metodo())
                && (vacio(e.region()) || vacio(e.comuna()) || vacio(e.calle()) || vacio(e.numero()))) {
            throw new BoletaInvalidaException("Para despacho a domicilio indica región, comuna, calle y número.");
        }
        return new Entrega(e.metodo(), e.nombre().trim(), e.apellidos().trim(), e.correo().trim().toLowerCase(),
                limpiar(e.telefono()), limpiar(e.region()), limpiar(e.comuna()), limpiar(e.calle()),
                limpiar(e.numero()), limpiar(e.unidad()));
    }

    private static boolean vacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private static String limpiar(String valor) {
        return vacio(valor) ? null : valor.trim();
    }
}
