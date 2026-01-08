package com.gateway.services;

import com.gateway.entities.Order;
import com.gateway.entities.Merchant;
import com.gateway.repositories.OrderRepository;
import com.gateway.repositories.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private MerchantRepository merchantRepository;
    
    public Order createOrder(Order order) {
        try {
            // Validate merchant exists
            if (order.getMerchant() == null || order.getMerchant().getId() == null) {
                return null;
            }
            
            // Get merchant from database
            Merchant merchant = merchantRepository.findById(order.getMerchant().getId()).orElse(null);
            if (merchant == null) {
                return null;
            }
            
            // Set merchant
            order.setMerchant(merchant);
            
            // Set default status if not provided
            if (order.getStatus() == null || order.getStatus().isEmpty()) {
                order.setStatus("created");
            }
            
            // Set default currency if not provided
            if (order.getCurrency() == null || order.getCurrency().isEmpty()) {
                order.setCurrency("INR");
            }
            
            // Save and return
            return orderRepository.save(order);
            
        } catch (Exception e) {
            System.err.println("Error creating order: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    public Optional<Order> getOrderById(String id) {
        return orderRepository.findById(id);
    }
    
    public List<Order> getOrdersByMerchant(UUID merchantId) {
        return orderRepository.findByMerchantId(merchantId);
    }
    
    public Order updateOrderStatus(String id, String status) {
        Optional<Order> optionalOrder = orderRepository.findById(id);
        if (optionalOrder.isEmpty()) return null;
        
        Order order = optionalOrder.get();
        order.setStatus(status);
        return orderRepository.save(order);
    }
}
