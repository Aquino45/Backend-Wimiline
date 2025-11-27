package wimi.wimilinemarket.controller;

import wimi.wimilinemarket.dto.PedidoRequestDTO;
import wimi.wimilinemarket.entities.Pedido;
import wimi.wimilinemarket.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService pedidoService;

    @PostMapping("/checkout")
    public ResponseEntity<?> procesarPedido(
            @RequestBody PedidoRequestDTO request,
            Authentication authentication
    ) {
        try {
            // Obtenemos el UUID del usuario directamente del token (configurado en tu JwtAuthenticationFilter)
            UUID usuarioId = UUID.fromString(authentication.getName());

            Pedido nuevoPedido = pedidoService.crearPedido(usuarioId, request);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Pedido creado con éxito",
                    "pedidoId", nuevoPedido.getPedidoId()
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
}