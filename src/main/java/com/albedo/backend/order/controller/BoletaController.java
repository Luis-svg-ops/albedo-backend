package com.albedo.backend.order.controller;

import com.albedo.backend.order.dto.BoletaResponse;
import com.albedo.backend.order.dto.CheckoutRequest;
import com.albedo.backend.order.dto.EstadoRequest;
import com.albedo.backend.order.service.BoletaService;
import com.albedo.backend.user.entity.Rol;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Los permisos por rol de cada ruta están en SecurityConfig. */
@RestController
@RequestMapping("/api/v1/boletas")
@Tag(name = "Boletas", description = "Checkout (solo CLIENTE) y consulta de órdenes de compra")
public class BoletaController {

    private final BoletaService service;

    public BoletaController(BoletaService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Comprar (checkout)",
            description = "Solo ROLE_CLIENTE. Crea la boleta con los productos del carrito, calcula el total y descuenta stock.")
    @ApiResponse(responseCode = "201", description = "Boleta creada")
    @ApiResponse(responseCode = "400", description = "Carrito o datos de entrega inválidos")
    @ApiResponse(responseCode = "403", description = "El usuario no es cliente (por ejemplo, un administrador)")
    @ApiResponse(responseCode = "409", description = "Stock insuficiente")
    public ResponseEntity<BoletaResponse> crear(@Valid @RequestBody CheckoutRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(auth.getName(), request));
    }

    @GetMapping("/mias")
    @Operation(summary = "Mis compras", description = "Solo ROLE_CLIENTE. Boletas del usuario dueño del token.")
    public List<BoletaResponse> mias(Authentication auth) {
        return service.listarDelCliente(auth.getName());
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas", description = "ROLE_ADMIN o ROLE_VENDEDOR.")
    public List<BoletaResponse> listar() {
        return service.listarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de una boleta",
            description = "Admin y vendedor ven cualquiera; un cliente solo las suyas.")
    @ApiResponse(responseCode = "404", description = "No existe o no pertenece al cliente")
    public BoletaResponse obtener(@PathVariable Long id, Authentication auth) {
        boolean puedeVerTodas = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equals(Rol.ADMIN) || r.equals(Rol.VENDEDOR));
        return service.obtener(id, auth.getName(), puedeVerTodas);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Cambiar estado", description = "Solo ROLE_ADMIN. Pendiente, En preparación, Enviado, Entregado o Cancelado.")
    public BoletaResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        return service.cambiarEstado(id, request.estado());
    }
}
