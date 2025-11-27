package wimi.wimilinemarket.service.impl;

import wimi.wimilinemarket.dto.PedidoRequestDTO;
import wimi.wimilinemarket.dto.StockUpdateDTO;
import wimi.wimilinemarket.entities.*;
import wimi.wimilinemarket.repository.*;
import wimi.wimilinemarket.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PedidoServiceImpl implements PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;
    @Autowired
    private ProductoRepository productoRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private DireccionRepository direccionRepository; // Opcional si usas direcciones
    @Autowired
    private PedidoItemRepository pedidoItemRepository;
    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Override
    @Transactional // Importante: Si falla algo, se deshacen todos los cambios (rollback)
    public Pedido crearPedido(UUID usuarioId, PedidoRequestDTO request) {

        // 1. Validar Usuario
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // 2. Crear Cabecera del Pedido
        Pedido pedido = new Pedido();
        pedido.setPedidoId(UUID.randomUUID());
        pedido.setUsuario(usuario);
        pedido.setEstado("PENDIENTE");
        // Si envías direccionId, descomenta esto:
        // if(request.getDireccionId() != null) {
        //    Direccion dir = direccionRepository.findById(request.getDireccionId()).orElse(null);
        //    pedido.setDireccion(dir);
        // }

        // Guardamos el pedido primero para tener la referencia (aunque Cascade también sirve)
        // pero necesitamos calcular el total antes de guardar definitivo.

        BigDecimal totalCalculado = BigDecimal.ZERO;

        // Usamos una lista temporal para los items si tu entidad Pedido tuviera la lista mapeada con Cascade.
        // Como tu entidad Pedido NO tiene la lista de items (@OneToMany mappedBy...) explicita en el código que subiste,
        // guardaremos los items manualmente referenciando al pedido.
        // **Nota:** Si agregas la relación @OneToMany en Pedido.java, esto sería más automático.
        // Asumiré que guardamos los items por separado.

        List<PedidoItem> itemsAGuardar = new ArrayList<>();

        for (PedidoRequestDTO.DetalleRequest itemRequest : request.getItems()) {
            Producto producto = productoRepository.findById(itemRequest.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

            // A. Validar Stock
            if (producto.getStock() < itemRequest.getCantidad()) {
                throw new RuntimeException("Stock insuficiente: " + producto.getNombre());
            }

            // B. Restar Stock
            int nuevoStock = producto.getStock() - itemRequest.getCantidad();
            producto.setStock(nuevoStock);
            productoRepository.save(producto);

            // 🚀 C. NOTIFICAR EN TIEMPO REAL A TODOS LOS CLIENTES
            // Enviamos al canal "/topic/stock" el dato actualizado
            simpMessagingTemplate   .convertAndSend("/topic/stock", new StockUpdateDTO(producto.getProductoId(), nuevoStock));

            // C. Calcular Subtotal
            BigDecimal subtotal = producto.getPrecio().multiply(new BigDecimal(itemRequest.getCantidad()));
            totalCalculado = totalCalculado.add(subtotal);

            // D. Crear Item
            PedidoItem item = new PedidoItem();
            item.setPedidoItemId(UUID.randomUUID());
            item.setPedido(pedido);
            item.setProducto(producto);
            item.setCantidad(itemRequest.getCantidad());
            item.setPrecioUnitario(producto.getPrecio()); // Precio al momento de la compra

            // Nota: PedidoItem no tiene campo "subtotal" en tu entidad, solo precio unitario y cantidad.
            // Si quisieras guardarlo, agrégalo a la entidad.

            itemsAGuardar.add(item);
        }

        pedido.setTotal(totalCalculado);

        // Guardamos el pedido final
        Pedido pedidoGuardado = pedidoRepository.save(pedido);
        pedidoItemRepository.saveAll(itemsAGuardar);
        return pedidoGuardado;
    }
}