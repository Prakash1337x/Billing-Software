package com.sivam.crackers.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "invoice_number", unique = true, nullable = false)
    private String invoiceNumber;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "invoice_date")
    private LocalDate invoiceDate;

    @Column(name = "gst_type")
    private String gstType; // INTRASTATE, INTERSTATE

    @Column(name = "gst_applicable", columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean gstApplicable = true;

    @Column(name = "subtotal", columnDefinition = "DECIMAL(12,2) DEFAULT 0.00")
    private Double subtotal = 0.0;

    @Column(name = "cgst", columnDefinition = "DECIMAL(12,2) DEFAULT 0.00")
    private Double cgst = 0.0;

    @Column(name = "sgst", columnDefinition = "DECIMAL(12,2) DEFAULT 0.00")
    private Double sgst = 0.0;

    @Column(name = "igst", columnDefinition = "DECIMAL(12,2) DEFAULT 0.00")
    private Double igst = 0.0;

    @Column(name = "total", columnDefinition = "DECIMAL(12,2) DEFAULT 0.00")
    private Double total = 0.0;

    @Column(name = "status")
    private String status = "PENDING"; // PENDING, PAID, OVERDUE

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<InvoiceItem> items;
}
