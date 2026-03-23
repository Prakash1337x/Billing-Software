package com.sivam.crackers;

import com.sivam.crackers.model.Customer;
import com.sivam.crackers.model.Invoice;
import com.sivam.crackers.model.InvoiceItem;
import com.sivam.crackers.model.Product;
import com.sivam.crackers.repository.CustomerRepository;
import com.sivam.crackers.repository.InvoiceRepository;
import com.sivam.crackers.repository.ProductRepository;
import com.sivam.crackers.service.CustomerService;
import com.sivam.crackers.service.InvoiceService;
import com.sivam.crackers.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class CrackersApplicationTests {

    @Autowired private CustomerService customerService;
    @Autowired private ProductService productService;
    @Autowired private InvoiceService invoiceService;
    @Autowired private CustomerRepository customerRepo;
    @Autowired private ProductRepository productRepo;
    @Autowired private InvoiceRepository invoiceRepo;

    @BeforeEach
    void setup() {
        invoiceRepo.deleteAll();
        customerRepo.deleteAll();
        productRepo.deleteAll();
    }

    // ---- Customer Tests ----

    @Test
    void testCreateAndFetchCustomer() {
        Customer c = new Customer(null, "Test Store", "9999900000", "33TEST123", "Tamil Nadu", "Test Addr", 0.0);
        Customer saved = customerService.saveCustomer(c);
        assertNotNull(saved.getId());
        assertEquals("Test Store", saved.getName());
    }

    @Test
    void testUpdateCustomer() {
        Customer c = customerService.saveCustomer(new Customer(null, "Old Name", "9000000001", null, "Tamil Nadu", null, 0.0));
        c.setName("New Name");
        Customer updated = customerService.updateCustomer(c.getId(), c);
        assertEquals("New Name", updated.getName());
    }

    @Test
    void testDeleteCustomer() {
        Customer c = customerService.saveCustomer(new Customer(null, "To Delete", "9000000002", null, "TN", null, 0.0));
        Long id = c.getId();
        customerService.deleteCustomer(id);
        assertFalse(customerService.getCustomerById(id).isPresent());
    }

    @Test
    void testSearchCustomers() {
        customerService.saveCustomer(new Customer(null, "Murugan Stores", "9000000003", null, "TN", null, 0.0));
        customerService.saveCustomer(new Customer(null, "Karthik Agency", "9000000004", null, "TN", null, 0.0));
        List<Customer> results = customerService.searchCustomers("murugan");
        assertEquals(1, results.size());
        assertEquals("Murugan Stores", results.get(0).getName());
    }

    // ---- Product Tests ----

    @Test
    void testCreateProduct() {
        Product p = new Product(null, "Test Sparkler", "3604", "Sparkler", 200.0, 28.0, 50, 20);
        Product saved = productService.saveProduct(p);
        assertNotNull(saved.getId());
        assertEquals("Test Sparkler", saved.getName());
        assertEquals(50, saved.getStockQty());
    }

    @Test
    void testLowStockDetection() {
        productService.saveProduct(new Product(null, "Low Stock Item", "3604", "Cracker", 300.0, 28.0, 5, 20));
        productService.saveProduct(new Product(null, "Normal Stock Item", "3604", "Aerial", 500.0, 28.0, 100, 20));
        List<Product> lowStock = productService.getLowStockProducts();
        assertEquals(1, lowStock.size());
        assertEquals("Low Stock Item", lowStock.get(0).getName());
    }

    @Test
    void testUpdateStock() {
        Product p = productService.saveProduct(new Product(null, "Stock Test", "3604", "Ground", 400.0, 28.0, 30, 20));
        productService.updateStock(p.getId(), -10);
        Product updated = productService.getProductById(p.getId()).orElseThrow();
        assertEquals(20, updated.getStockQty());
    }

    // ---- Invoice Tests ----

    @Test
    void testCreateInvoiceIntrastate() {
        Customer c = customerService.saveCustomer(new Customer(null, "Invoice Customer", "9000000005", "33TEST001", "Tamil Nadu", null, 0.0));
        Product p = productService.saveProduct(new Product(null, "Bijli", "3604", "Cracker", 240.0, 28.0, 50, 20));

        Invoice inv = new Invoice();
        inv.setCustomer(c);
        inv.setInvoiceDate(LocalDate.now());
        inv.setGstType("INTRASTATE");
        inv.setGstApplicable(true);
        inv.setStatus("PENDING");

        InvoiceItem item = new InvoiceItem();
        item.setProduct(p);
        item.setQty(10);
        item.setRate(240.0);
        inv.setItems(List.of(item));

        Invoice saved = invoiceService.createInvoice(inv);
        assertNotNull(saved.getId());
        assertNotNull(saved.getInvoiceNumber());
        assertTrue(saved.getInvoiceNumber().startsWith("INV-"));
        assertEquals(2400.0, saved.getSubtotal());
        assertEquals(336.0, saved.getCgst(), 1.0);
        assertEquals(336.0, saved.getSgst(), 1.0);
        assertEquals(3072.0, saved.getTotal(), 1.0);
    }

    @Test
    void testCreateInvoiceInterstate() {
        Customer c = customerService.saveCustomer(new Customer(null, "Interstate Customer", "9000000006", "29TEST001", "Karnataka", null, 0.0));
        Product p = productService.saveProduct(new Product(null, "Rocket Pack", "3604", "Aerial", 650.0, 28.0, 100, 20));

        Invoice inv = new Invoice();
        inv.setCustomer(c);
        inv.setInvoiceDate(LocalDate.now());
        inv.setGstType("INTERSTATE");
        inv.setGstApplicable(true);
        inv.setStatus("PENDING");

        InvoiceItem item = new InvoiceItem();
        item.setProduct(p);
        item.setQty(5);
        item.setRate(650.0);
        inv.setItems(List.of(item));

        Invoice saved = invoiceService.createInvoice(inv);
        assertEquals(3250.0, saved.getSubtotal());
        assertEquals(910.0, saved.getIgst(), 1.0);
        assertEquals(0.0, saved.getCgst());
        assertEquals(4160.0, saved.getTotal(), 1.0);
    }

    @Test
    void testUpdateInvoiceStatus() {
        Customer c = customerService.saveCustomer(new Customer(null, "Status Customer", "9000000007", null, "TN", null, 0.0));
        Product p = productService.saveProduct(new Product(null, "Flower Pot", "3604", "Ground", 420.0, 28.0, 80, 20));

        Invoice inv = new Invoice();
        inv.setCustomer(c);
        inv.setGstType("INTRASTATE");
        inv.setGstApplicable(true);
        inv.setStatus("PENDING");
        InvoiceItem item = new InvoiceItem();
        item.setProduct(p); item.setQty(2); item.setRate(420.0);
        inv.setItems(List.of(item));
        Invoice saved = invoiceService.createInvoice(inv);

        Invoice updated = invoiceService.updateInvoiceStatus(saved.getId(), "PAID");
        assertEquals("PAID", updated.getStatus());
    }

    @Test
    void testStockReducedOnInvoiceCreate() {
        Customer c = customerService.saveCustomer(new Customer(null, "Stock Customer", "9000000008", null, "TN", null, 0.0));
        Product p = productService.saveProduct(new Product(null, "Sparkler Check", "3604", "Sparkler", 180.0, 28.0, 60, 20));

        Invoice inv = new Invoice();
        inv.setCustomer(c);
        inv.setGstType("INTRASTATE");
        inv.setGstApplicable(true);
        inv.setStatus("PENDING");
        InvoiceItem item = new InvoiceItem();
        item.setProduct(p); item.setQty(15); item.setRate(180.0);
        inv.setItems(List.of(item));
        invoiceService.createInvoice(inv);

        Product updated = productService.getProductById(p.getId()).orElseThrow();
        assertEquals(45, updated.getStockQty());
    }

    @Test
    void testDashboardStats() {
        Customer c = customerService.saveCustomer(new Customer(null, "Dash Customer", "9000000009", null, "TN", null, 0.0));
        Product p = productService.saveProduct(new Product(null, "Dash Product", "3604", "Cracker", 500.0, 28.0, 100, 20));

        Invoice inv = new Invoice();
        inv.setCustomer(c);
        inv.setGstType("INTRASTATE");
        inv.setGstApplicable(true);
        inv.setStatus("PENDING");
        InvoiceItem item = new InvoiceItem();
        item.setProduct(p); item.setQty(1); item.setRate(500.0);
        inv.setItems(List.of(item));
        invoiceService.createInvoice(inv);

        var stats = invoiceService.getDashboardStats();
        assertEquals(1L, stats.get("totalInvoices"));
        assertTrue((Long) stats.get("pendingInvoices") >= 1);
    }
}
