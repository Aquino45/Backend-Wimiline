package wimi.wimilinemarket.dto;

import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class PedidoRequestDTO {
    // Si quisieras enviar una dirección, aquí iría el direccionId
    private UUID direccionId;
    private List<DetalleRequest> items;

    @Data
    public static class DetalleRequest {
        private UUID productoId;
        private Integer cantidad;
    }
}