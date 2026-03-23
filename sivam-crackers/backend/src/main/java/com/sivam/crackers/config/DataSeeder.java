package com.sivam.crackers.config;

import com.sivam.crackers.model.*;
import com.sivam.crackers.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private CustomerRepository customerRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private InvoiceRepository invoiceRepo;
    @Autowired private BusinessProfileRepository profileRepo;

    @Override
    public void run(String... args) {
        // Seed business profile
        if (profileRepo.count() == 0) {
            BusinessProfile bp = new BusinessProfile();
            bp.setBusinessName("Sivam Crackers");
            bp.setTagline("Sivakasi, TN");
            bp.setGstin("33AABCS1234A1Z5");
            bp.setPhone("9876543210");
            bp.setAddress("No. 42, Sivakasi Main Road, Sivakasi - 626123");
            bp.setBrandColor("#E8472A");
            bp.setLogoIcon("✦");
            profileRepo.save(bp);
        }

        // Seed customers
        if (customerRepo.count() == 0) {
            Customer c1 = new Customer(null, "Murugan Stores", "9876543210", "33AABCM1234F1Z5", "Tamil Nadu", "", 0.0);
            Customer c2 = new Customer(null, "Rajan Wholesale", "9845678901", "29AABCR5678G1Z2", "Karnataka", "", 55000.0);
            Customer c3 = new Customer(null, "Selvi Crackers", "9123456789", "33AABCS9012H1Z8", "Tamil Nadu", "", 0.0);
            Customer c4 = new Customer(null, "Diwali Mart", "9234567890", "27AABCD3456I1Z1", "Maharashtra", "", 88000.0);
            Customer c5 = new Customer(null, "Karthik Agency", "9345678901", "33AABCK7890J1Z4", "Tamil Nadu", "", 0.0);
            customerRepo.saveAll(List.of(c1, c2, c3, c4, c5));
        }

        // Seed products
        if (productRepo.count() == 0) {
            Product p1 = new Product(null, "1000 wala series", "3604", "Garland", 850.0, 28.0, 12, 20);
            Product p2 = new Product(null, "Sky shot 10s", "3604", "Aerial", 1200.0, 28.0, 8, 20);
            Product p3 = new Product(null, "Flower pot large", "3604", "Ground", 420.0, 28.0, 45, 20);
            Product p4 = new Product(null, "Sparkler 30cm", "3604", "Sparkler", 180.0, 28.0, 120, 20);
            Product p5 = new Product(null, "Bijli 100s", "3604", "Cracker", 240.0, 28.0, 88, 20);
            Product p6 = new Product(null, "Rocket 5s pack", "3604", "Aerial", 650.0, 28.0, 52, 20);
            productRepo.saveAll(List.of(p1, p2, p3, p4, p5, p6));
        }

        // Seed invoices
        if (invoiceRepo.count() == 0) {
            List<Customer> customers = customerRepo.findAll();
            List<Product> products = productRepo.findAll();

            if (customers.size() >= 5 && products.size() >= 3) {
                createSeedInvoice("INV-0034", customers.get(4), products.get(2), 60, "INTRASTATE", "PAID", LocalDate.of(2026, 3, 12));
                createSeedInvoice("INV-0035", customers.get(3), products.get(0), 80, "INTERSTATE", "OVERDUE", LocalDate.of(2026, 3, 14));
                createSeedInvoice("INV-0036", customers.get(2), products.get(3), 40, "INTRASTATE", "PAID", LocalDate.of(2026, 3, 15));
                createSeedInvoice("INV-0037", customers.get(1), products.get(4), 120, "INTERSTATE", "PENDING", LocalDate.of(2026, 3, 17));
                createSeedInvoice("INV-0038", customers.get(0), products.get(1), 10, "INTRASTATE", "PAID", LocalDate.of(2026, 3, 18));
            }
        }
    }

    private void createSeedInvoice(String invNo, Customer customer, Product product, int qty,
                                    String gstType, String status, LocalDate date) {
        Invoice inv = new Invoice();
        inv.setInvoiceNumber(invNo);
        inv.setCustomer(customer);
        inv.setInvoiceDate(date);
        inv.setGstType(gstType);
        inv.setGstApplicable(true);
        inv.setStatus(status);

        InvoiceItem item = new InvoiceItem();
        item.setProduct(product);
        item.setQty(qty);
        item.setRate(product.getPricePerBox());
        item.setAmount(qty * product.getPricePerBox());
        item.setInvoice(inv);

        double sub = item.getAmount();
        inv.setSubtotal(sub);
        if ("INTERSTATE".equals(gstType)) {
            inv.setIgst(Math.round(sub * 0.28 * 100.0) / 100.0);
            inv.setCgst(0.0); inv.setSgst(0.0);
            inv.setTotal(Math.round((sub + inv.getIgst()) * 100.0) / 100.0);
        } else {
            inv.setCgst(Math.round(sub * 0.14 * 100.0) / 100.0);
            inv.setSgst(Math.round(sub * 0.14 * 100.0) / 100.0);
            inv.setIgst(0.0);
            inv.setTotal(Math.round((sub + inv.getCgst() + inv.getSgst()) * 100.0) / 100.0);
        }
        inv.setItems(List.of(item));
        invoiceRepo.save(inv);
    }
}
