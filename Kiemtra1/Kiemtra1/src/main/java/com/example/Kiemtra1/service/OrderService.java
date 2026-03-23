package com.example.Kiemtra1.service;

import com.example.Kiemtra1.dto.CartItem;
import com.example.Kiemtra1.model.Order;
import com.example.Kiemtra1.model.OrderDetail;
import com.example.Kiemtra1.model.Product;
import com.example.Kiemtra1.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;

    public OrderService(OrderRepository orderRepository, ProductService productService) {
        this.orderRepository = orderRepository;
        this.productService = productService;
    }

    @Transactional
    public Order checkout(List<CartItem> cartItems, String customerName, String phoneNumber, String address, String note) {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        Order order = new Order();
        order.setCreatedAt(LocalDateTime.now());
        order.setCustomerName(customerName);
        order.setPhoneNumber(phoneNumber);
        order.setAddress(address);
        order.setNote(note);

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            Product product = productService.getById(cartItem.getProductId());
            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setQuantity(cartItem.getQuantity());
            detail.setPrice(product.getPrice());
            detail.setTotal(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            totalAmount = totalAmount.add(detail.getTotal());
            order.addOrderDetail(detail);
        }

        order.setTotalAmount(totalAmount);
        return orderRepository.save(order);
    }
}
