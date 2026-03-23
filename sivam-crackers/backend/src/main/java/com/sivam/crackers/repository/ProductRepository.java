package com.sivam.crackers.repository;

import com.sivam.crackers.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByStockQtyLessThan(Integer threshold);
    List<Product> findByNameContainingIgnoreCase(String name);
}
