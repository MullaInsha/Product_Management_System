package com.ty.service;

import com.ty.entity.Cart;
import com.ty.entity.Product;
import com.ty.entity.User;
import com.ty.repository.CartRepository;
import com.ty.repository.ProductRepository;
import com.ty.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CartService {
    
    @Autowired
    private CartRepository cartRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Add product to user's cart (ROLE_USER only)
    public Cart addToCart(Long userId, Long productId, int quantity) {
        User user = userRepository.findById(userId).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);
        
        if (user == null || product == null) {
            return null;
        }
        
        // Check if product already in cart
        Cart existingCart = cartRepository.findByUserIdAndProductId(userId, productId);
        if (existingCart != null) {
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            return cartRepository.save(existingCart);
        }
        
        // Create new cart item
        Cart cart = new Cart();
        cart.setUser(user);
        cart.setProductId(productId);
        cart.setProductName(product.getName());
        cart.setPrice(product.getPrice());
        cart.setQuantity(quantity);
        return cartRepository.save(cart);
    }
    
    // Get user's cart
    public List<Cart> getUserCart(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            return cartRepository.findByUser(user);
        }
        return null;
    }
}
