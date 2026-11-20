package com.example.demo.controller;

import com.example.demo.model.order;
import com.example.demo.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.HashSet;
import java.math.BigDecimal;
import com.example.demo.repository.productRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepo;

    private final productRepository products;

    public OrderController(OrderRepository orderRepo, productRepository products) {
        this.orderRepo = orderRepo;
        this.products = products;
    }

    // 1. The POST method for customers to place new orders
    @Transactional
    @PostMapping
    public order placeOrder(@RequestBody order order) {
        
        if (order.getOrderType() == null) order.setOrderType("ONCE");
        if (!List.of("ONCE", "MONTHLY").contains(order.getOrderType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose ONCE or MONTHLY");
        }
        order.setId(null);
        order.setStatus("PENDING");
        if (order.getCustomerName() == null || order.getCustomerName().isBlank() ||
                order.getAddress() == null || order.getAddress().isBlank() ||
                order.getPhone() == null || !order.getPhone().matches("[6-9][0-9]{9}") ||
                !("533005".equals(order.getPinCode()) || "533002".equals(order.getPinCode())) ||
                order.getItems() == null || order.getItems().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check your cart and delivery details");
        }
        var seen = new HashSet<Long>();
        var total = BigDecimal.ZERO;
        for (var item : order.getItems()) {
            if (item == null || item.getProduct() == null || item.getProduct().getId() == null ||
                    !seen.add(item.getProduct().getId()) || item.getQuantity() == null || item.getQuantity() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid cart item");
            }
            var product = products.findById(item.getProduct().getId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product"));
            if (!product.isActive() || product.getPrice() == null || product.getStockQuantity() == null ||
                    item.getQuantity() > product.getStockQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item unavailable");
            }
            item.setId(null);
            item.setOrder(order);
            item.setProduct(product);
            item.setPrice(product.getPrice());
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        order.setTotalAmount(total);
        return orderRepo.save(order);
    }

    // 2. The GET method for you/your employees to view all incoming orders later!
    @GetMapping
    public List<order> getAllOrders() {
        return orderRepo.findAll();
    }
}