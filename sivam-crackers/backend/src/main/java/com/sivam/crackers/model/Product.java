package com.sivam.crackers.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String hsn = "3604";

    private String category;

    @Column(name = "price_per_box", nullable = false)
    private Double pricePerBox;

    @Column(name = "gst_percent", columnDefinition = "DECIMAL(5,2) DEFAULT 28.00")
    private Double gstPercent = 28.0;

    @Column(name = "stock_qty", columnDefinition = "INT DEFAULT 0")
    private Integer stockQty = 0;

    @Column(name = "low_stock_threshold", columnDefinition = "INT DEFAULT 20")
    private Integer lowStockThreshold = 20;
}
