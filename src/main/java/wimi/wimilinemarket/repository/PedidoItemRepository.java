package wimi.wimilinemarket.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import wimi.wimilinemarket.entities.PedidoItem;
import java.util.UUID;

public interface PedidoItemRepository extends JpaRepository<PedidoItem, UUID> {}