package cl.pixelplay.controller;

import cl.pixelplay.dto.CompraRequest;
import cl.pixelplay.model.Compra;
import cl.pixelplay.service.CompraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compras")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
@Tag(name = "4. Compras", description = "Compra del carrito y boletas del usuario de la sesión")
public class CompraController {

    private final CompraService compraService;

    // La compra siempre queda a nombre del usuario del token, nunca de un id enviado por el cliente
    @Operation(summary = "Comprar el carrito",
            description = "Valida y descuenta stock y calcula el total con los precios de la base, en una sola transacción")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compra registrada"),
            @ApiResponse(responseCode = "400", description = "Stock insuficiente o datos inválidos"),
            @ApiResponse(responseCode = "401", description = "Sin sesión")
    })
    @PostMapping
    public ResponseEntity<Compra> comprar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CompraRequest pedido) {
        return ResponseEntity.status(HttpStatus.CREATED).body(compraService.comprar(jwt.getSubject(), pedido));
    }

    @Operation(summary = "Boletas del usuario de la sesión")
    @GetMapping("/mias")
    public ResponseEntity<List<Compra>> mias(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(compraService.listarDelUsuario(jwt.getSubject()));
    }

    @Operation(summary = "Todas las boletas (solo ADMIN)")
    @GetMapping
    public ResponseEntity<List<Compra>> todas() {
        return ResponseEntity.ok(compraService.listarTodas());
    }
}
