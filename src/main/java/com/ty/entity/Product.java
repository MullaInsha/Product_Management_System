package com.ty.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    @NotBlank(message = "Description is required")
    private String description;
    private long price;
    
    @Min(value = 0, message = "Quantity cannot be negative")
    private int quantity;
    
    private boolean enabled;  // to enable/disable products
    
    // Getters and Setters
}

