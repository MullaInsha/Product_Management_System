package com.ty.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ty.entity.Cart;
import com.ty.entity.Order;
import com.ty.entity.OrderItem;
import com.ty.entity.Product;
import com.ty.entity.User;
import com.ty.exception.InsufficientInventoryException;
import com.ty.repository.CartRepository;
import com.ty.repository.OrderItemRepository;
import com.ty.repository.OrderRepository;
import com.ty.repository.ProductRepository;

import jakarta.transaction.Transactional;
@Service
@Transactional(rollbackOn = Exception.class)  // ALL OPERATIONS ATOMIC
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserService userService;
    
    public Order placeOrder(Long userId) {
        // 1. BUSINESS RULE: Validate ROLE_USER
        if (!"ROLE_USER".equals(userService.getUserRole(userId))) {
            throw new RuntimeException("Only ROLE_USER can place orders");
        }
        
        // 2. BUSINESS RULE: Check cart not empty
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        
        // 3. BUSINESS RULE: Validate inventory for ALL items
        for (Cart cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId()).orElse(null);
            if (product == null || !product.isEnabled()) {
                throw new RuntimeException("Product not available: " + cartItem.getProductName());
            }
            
            // CRITICAL: Check inventory availability
            if (product.getQuantity() < cartItem.getQuantity()) {
            	throw new InsufficientInventoryException(
            	        "Insufficient inventory for " + cartItem.getProductName() + 
            	        ". Available: " + product.getQuantity() + ", Requested: " + cartItem.getQuantity());
            }
        }
        
        // 4. Create order + calculate total
        Order order = new Order();
        User user = userService.findUserById(userId);
        order.setUser(user);
        
        Long totalAmount = cartItems.stream()
            .mapToLong(cart -> cart.getPrice() * cart.getQuantity())
            .sum();
        order.setTotalAmount(totalAmount);
        
        // 5. Save order (Transactional)
        Order savedOrder = orderRepository.save(order);
        
        // 6. Create order items
        for (Cart cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(savedOrder);
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItemRepository.save(orderItem);
        }
        
        // 7. BUSINESS RULE: Reduce inventory (Transactional)
        for (Cart cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId()).get();
            product.setQuantity(product.getQuantity() - cartItem.getQuantity()); // REDUCE STOCK
            productRepository.save(product);
        }
        
        // 8. Clear cart (Transactional)
        cartRepository.deleteAll(cartItems);
        
        return savedOrder;
    }
}
