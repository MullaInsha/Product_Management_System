package com.ty.controller;

import com.ty.dto.ProductSummaryDto;
import com.ty.entity.Cart;
import com.ty.entity.Order;
import com.ty.entity.Product;
import com.ty.entity.User;
import com.ty.repository.CartRepository;
import com.ty.repository.OrderRepository;
import com.ty.service.CartService;
import com.ty.service.OrderService;
import com.ty.service.ProductService;
import com.ty.service.UserService;

import jakarta.validation.Valid;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private CartService cartService;
    
    
    @Autowired
    private CartRepository cartRepository;
    
    
    
    //Add these autowired dependencies at the top with other @Autowired
    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    // Add product, only for admin
    @PostMapping
    public ResponseEntity<String> addProduct(@Valid @RequestBody Product product, @RequestParam Long userId) {
        if (userService.isAdmin(userId)) {
            productService.saveProduct(product);
            return new ResponseEntity<>("Product added successfully.", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("You must be an admin to add a product.", HttpStatus.FORBIDDEN);
        }
    }

    // Update product's price and quantity, only for admin
    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable Long id,
                                                @RequestParam Long userId,
                                                @RequestParam(required = false) Long price,
                                                @RequestParam(required = false) Integer quantity) {
        if (userService.isAdmin(userId)) {
            Product product = productService.getProductById(id);
            if (product != null) {
                if (price != null) product.setPrice(price);
                if (quantity != null) product.setQuantity(quantity);
                productService.saveProduct(product);
                return new ResponseEntity<>("Product updated successfully.", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Product not found.", HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>("You must be an admin to update a product.", HttpStatus.FORBIDDEN);
        }
    }
 // View all products - accessible to ROLE_USER and ADMIN
//    @GetMapping
//    public ResponseEntity<?> getAllProducts(@RequestParam Long userId) {
//        if (userService.isAdmin(userId) || 
//            "ROLE_USER".equals(userService.getUserRole(userId))) {
//            List<Product> products = productService.getAllProducts();
//            return new ResponseEntity<>(products, HttpStatus.OK);
//        } else {
//            return new ResponseEntity<>("Access denied. Must be ROLE_USER or ADMIN.", HttpStatus.FORBIDDEN);
//        }
//    }
    
    @GetMapping
    public ResponseEntity<List<ProductSummaryDto>> getAllProducts(@RequestParam Long userId) {
        if (userService.isAdmin(userId) || "ROLE_USER".equals(userService.getUserRole(userId))) {
            List<Product> products = productService.getAllProducts();
            List<ProductSummaryDto> summaries = products.stream()
                .map(this::toSummaryDto)  // ← 1 line change!
                .collect(Collectors.toList());
            return new ResponseEntity<>(summaries, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
    }


    // Add to cart - ROLE_USER only
    @PostMapping("/cart")
    public ResponseEntity<?> addToCart(@RequestParam Long userId, 
                                      @RequestParam Long productId, 
                                      @RequestParam(defaultValue = "1") int quantity) {
        if ("ROLE_USER".equals(userService.getUserRole(userId))) {
            Cart cart = cartService.addToCart(userId, productId, quantity);
            if (cart != null) {
                return new ResponseEntity<>("Product added to cart successfully.", HttpStatus.CREATED);
            } else {
                return new ResponseEntity<>("Product or User not found.", HttpStatus.BAD_REQUEST);
            }
        } else {
            return new ResponseEntity<>("Only ROLE_USER can add to cart.", HttpStatus.FORBIDDEN);
        }
    }

    // View cart - ROLE_USER only
    @GetMapping("/cart")
    public ResponseEntity<?> getUserCart(@RequestParam Long userId) {
        if ("ROLE_USER".equals(userService.getUserRole(userId))) {
            List<Cart> cartItems = cartService.getUserCart(userId);
            return new ResponseEntity<>(cartItems, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Only ROLE_USER can view cart.", HttpStatus.FORBIDDEN);
        }
    }
 // Update cart item quantity - ROLE_USER only
    @PutMapping("/cart")
    public ResponseEntity<String> updateCartItem(@RequestParam Long userId, 
                                                @RequestParam Long productId, 
                                                @RequestParam int quantity) {
        if ("ROLE_USER".equals(userService.getUserRole(userId))) {
            Cart cartItem = cartRepository.findByUserIdAndProductId(userId, productId);
            if (cartItem != null) {
                cartItem.setQuantity(quantity);
                cartRepository.save(cartItem);
                return new ResponseEntity<>("Cart updated successfully.", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Cart item not found.", HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>("Only ROLE_USER can update cart.", HttpStatus.FORBIDDEN);
        }
    }
 // Remove from cart - ROLE_USER only
    @DeleteMapping("/cart")
    public ResponseEntity<String> removeFromCart(@RequestParam Long userId, 
                                               @RequestParam Long productId) {
        if ("ROLE_USER".equals(userService.getUserRole(userId))) {
            Cart cartItem = cartRepository.findByUserIdAndProductId(userId, productId);
            if (cartItem != null) {
                cartRepository.delete(cartItem);
                return new ResponseEntity<>("Product removed from cart.", HttpStatus.OK);
            } else {
                return new ResponseEntity<>("Cart item not found.", HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>("Only ROLE_USER can remove from cart.", HttpStatus.FORBIDDEN);
        }
    }

 //

    // Place Order - ROLE_USER only (empties cart)
//    @PostMapping("/order")
//    public ResponseEntity<?> placeOrder(@RequestParam Long userId) {
//        if ("ROLE_USER".equals(userService.getUserRole(userId))) {
//            try {
//                Order order = orderService.placeOrder(userId);
//                return new ResponseEntity<>("Order placed successfully. Order ID: " + order.getId(), HttpStatus.CREATED);
//            } catch (Exception e) {
//                return new ResponseEntity<>("Failed to place order: " + e.getMessage(), HttpStatus.BAD_REQUEST);
//            }
//        } else {
//            return new ResponseEntity<>("Only ROLE_USER can place orders.", HttpStatus.FORBIDDEN);
//        }
//    }
    @PostMapping("/order")
    public ResponseEntity<?> placeOrder(@RequestParam Long userId) {
        if (!"ROLE_USER".equals(userService.getUserRole(userId))) {  // Keep role check
            throw new RuntimeException("Only ROLE_USER can place orders");  // Throw instead
        }
        Order order = orderService.placeOrder(userId);  // GlobalHandler catches service errors
        return new ResponseEntity<>("Order placed successfully. Order ID: " + order.getId(), HttpStatus.CREATED);
    }

   
    @GetMapping("/orders")
    public ResponseEntity<?> getUserOrders(@RequestParam Long userId) {
        if ("ROLE_USER".equals(userService.getUserRole(userId))) {
            List<Order> orders = orderRepository.findByUserId(userId);
            return new ResponseEntity<>(orders, HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Only ROLE_USER can view orders.", HttpStatus.FORBIDDEN);
        }
    }
    
    @PutMapping("/{id}/enable-disable")
    public ResponseEntity<String> enableDisableProduct(@PathVariable Long id,
                                                       @RequestParam Long userId,
                                                       @RequestParam boolean enabled) {
       
        if (userService.isAdmin(userId)) {
            try {
                Product updatedProduct = productService.enableDisableProduct(id, enabled);
                return new ResponseEntity<>("Product enabled/disabled successfully.", HttpStatus.OK);
            } catch (RuntimeException e) {
                return new ResponseEntity<>(e.getMessage(), HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>("You must be an admin to enable/disable a product.", HttpStatus.FORBIDDEN);
        }
    }
    
 // Add to ProductController.java
    private ProductSummaryDto toSummaryDto(Product product) {
        ProductSummaryDto dto = new ProductSummaryDto();
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());        
        dto.setQuantity(product.getQuantity());  

        return dto;
    }






   

    
}
