package com.cea.orders.resource;

import com.cea.orders.dto.OrderDTO;
import com.cea.orders.exception.OrderNotFoundException;
import com.cea.orders.repository.OrderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "Consulta de pedidos — fonte da verdade usada pelo agente de IA de pós-venda")
public class OrderController {

    private final OrderRepository repository;

    public OrderController(OrderRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{orderNumber}")
    @Operation(summary = "Consulta um pedido pelo número, incluindo elegibilidade de troca/devolução")
    public OrderDTO getByOrderNumber(@PathVariable String orderNumber) {
        return repository.findByOrderNumber(orderNumber)
                .map(OrderDTO::from)
                .orElseThrow(() -> new OrderNotFoundException(orderNumber));
    }

    @GetMapping
    @Operation(summary = "Lista os pedidos de um cliente pelo documento (CPF)")
    public List<OrderDTO> listByCustomer(@RequestParam String customerDocument) {
        return repository.findByCustomerDocumentOrderByCreatedAtDesc(customerDocument)
                .stream().map(OrderDTO::from).toList();
    }
}
