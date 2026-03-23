package com.sivam.crackers.repository;

import com.sivam.crackers.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);
    List<Invoice> findByStatus(String status);
    List<Invoice> findByCustomerId(Long customerId);

    @Query("SELECT COALESCE(SUM(i.total), 0) FROM Invoice i WHERE i.status = 'PAID'")
    Double sumPaidRevenue();

    @Query("SELECT COALESCE(SUM(i.cgst + i.sgst + i.igst), 0) FROM Invoice i WHERE i.status = 'PAID'")
    Double sumGstCollected();

    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(i.invoiceNumber, 5) AS int)), 0) FROM Invoice i WHERE i.invoiceNumber LIKE 'INV-%'")
    Integer findMaxInvoiceSeq();
}
