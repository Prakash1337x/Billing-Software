package com.sivam.crackers.service;

import com.sivam.crackers.model.Invoice;
import com.sivam.crackers.model.InvoiceItem;
import com.sivam.crackers.repository.InvoiceRepository;
import com.sivam.crackers.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class InvoiceService {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ProductRepository productRepository;

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    public List<Invoice> getInvoicesByStatus(String status) {
        return invoiceRepository.findByStatus(status);
    }

    public List<Invoice> getInvoicesByCustomer(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId);
    }

    @Transactional
    public Invoice createInvoice(Invoice invoice) {
        // Generate invoice number
        Integer maxSeq = invoiceRepository.findMaxInvoiceSeq();
        int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;
        invoice.setInvoiceNumber(String.format("INV-%04d", nextSeq));

        if (invoice.getInvoiceDate() == null) {
            invoice.setInvoiceDate(LocalDate.now());
        }

        // Calculate totals
        calculateTotals(invoice);

        // Link items to invoice and reduce stock
        if (invoice.getItems() != null) {
            for (InvoiceItem item : invoice.getItems()) {
                item.setInvoice(invoice);
                // Reduce stock
                if (item.getProduct() != null && item.getProduct().getId() != null) {
                    productRepository.findById(item.getProduct().getId()).ifPresent(p -> {
                        p.setStockQty(Math.max(0, p.getStockQty() - item.getQty()));
                        productRepository.save(p);
                    });
                }
            }
        }

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public Invoice updateInvoiceStatus(Long id, String status) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found: " + id));
        invoice.setStatus(status);
        return invoiceRepository.save(invoice);
    }

    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }

    public Map<String, Object> getDashboardStats() {
        long total = invoiceRepository.count();
        long pending = invoiceRepository.findByStatus("PENDING").size();
        long overdue = invoiceRepository.findByStatus("OVERDUE").size();
        long paid = invoiceRepository.findByStatus("PAID").size();
        Double revenue = invoiceRepository.sumPaidRevenue();
        Double gst = invoiceRepository.sumGstCollected();

        return Map.of(
            "totalInvoices", total,
            "pendingInvoices", pending + overdue,
            "paidInvoices", paid,
            "revenue", revenue != null ? revenue : 0.0,
            "gstCollected", gst != null ? gst : 0.0
        );
    }

    private void calculateTotals(Invoice invoice) {
        double subtotal = 0;
        if (invoice.getItems() != null) {
            for (InvoiceItem item : invoice.getItems()) {
                item.setAmount(item.getQty() * item.getRate());
                subtotal += item.getAmount();
            }
        }
        invoice.setSubtotal(subtotal);

        if (Boolean.TRUE.equals(invoice.getGstApplicable())) {
            if ("INTERSTATE".equalsIgnoreCase(invoice.getGstType())) {
                double igst = subtotal * 0.28;
                invoice.setIgst(Math.round(igst * 100.0) / 100.0);
                invoice.setCgst(0.0);
                invoice.setSgst(0.0);
                invoice.setTotal(Math.round((subtotal + igst) * 100.0) / 100.0);
            } else {
                double cgst = subtotal * 0.14;
                double sgst = subtotal * 0.14;
                invoice.setCgst(Math.round(cgst * 100.0) / 100.0);
                invoice.setSgst(Math.round(sgst * 100.0) / 100.0);
                invoice.setIgst(0.0);
                invoice.setTotal(Math.round((subtotal + cgst + sgst) * 100.0) / 100.0);
            }
        } else {
            invoice.setCgst(0.0);
            invoice.setSgst(0.0);
            invoice.setIgst(0.0);
            invoice.setTotal(subtotal);
        }
    }
}
