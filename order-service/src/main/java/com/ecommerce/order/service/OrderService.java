package com.ecommerce.order.service;

import com.ecommerce.order.client.ProductClient;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.dto.OrderResponse;
import com.ecommerce.order.dto.Product;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;

    @Transactional
    @CircuitBreaker(name = "productService", fallbackMethod = "placeOrderFallback")
    @Retry(name = "productService")
    public OrderResponse placeOrder(OrderRequest orderRequest) {
        Product product = productClient.getProductById(orderRequest.getProductId());

        productClient.reduceQuantity(orderRequest.getProductId(), orderRequest.getQuantity());

        Double totalAmount = product.getPrice() * orderRequest.getQuantity();

        Order order = new Order();
        order.setProductId(orderRequest.getProductId());
        order.setQuantity(orderRequest.getQuantity());
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        return new OrderResponse(savedOrder.getId(), "SUCCESS", totalAmount);
    }

    public OrderResponse placeOrderFallback(OrderRequest orderRequest, Exception ex) {
        return new OrderResponse("FAILED");
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}

