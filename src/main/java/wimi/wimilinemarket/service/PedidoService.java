package wimi.wimilinemarket.service;

import wimi.wimilinemarket.dto.PedidoRequestDTO;
import wimi.wimilinemarket.entities.Pedido;
import java.util.UUID;

public interface PedidoService {
    Pedido crearPedido(UUID usuarioId, PedidoRequestDTO request);
}