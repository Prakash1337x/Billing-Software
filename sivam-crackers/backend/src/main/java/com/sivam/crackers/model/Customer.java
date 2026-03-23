package com.sivam.crackers.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String whatsapp;

    private String gstin;

    private String state;

    private String address;

    @Column(name = "balance", columnDefinition = "DECIMAL(12,2) DEFAULT 0.00")
    private Double balance = 0.0;
}
