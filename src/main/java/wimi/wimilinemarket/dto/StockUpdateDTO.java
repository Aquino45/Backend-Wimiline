package wimi.wimilinemarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.UUID;

@Data
@AllArgsConstructor
public class StockUpdateDTO {
    private UUID productoId;
    private Integer nuevoStock;
}