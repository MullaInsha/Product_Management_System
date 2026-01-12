package com.ty.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ty.entity.Product;
import com.ty.entity.User;
import com.ty.repository.ProductRepository;
import com.ty.repository.UserRepository;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;
    // Admin adds a product
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    // Admin updates a product's price and quantity
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setQuantity(updatedProduct.getQuantity());
        
        return productRepository.save(existingProduct);
    }

    // Admin enables or disables a product
    public Product enableDisableProduct(Long id, boolean enable) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.setEnabled(enable);
        return productRepository.save(product);
    }
   
    // User views products
    public List<Product> getAllProducts() {
        return productRepository.findByEnabledTrue(); // Only enabled products
    }

	
	
	
	 // Retrieve product by ID
    public Product getProductById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // Save or update product
    public void saveProduct(Product product) {
        productRepository.save(product);
    }
    
// // In ProductService interface
//    public List<Product> getAllProducts();
//
//    // In ProductService implementation
//    @Override
//    public List<Product> getAllProducts() {
//        return productRepository.findAll(); // Assuming you have a repository
//    }

    
}

