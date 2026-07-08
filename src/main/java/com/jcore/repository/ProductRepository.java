package com.jcore.repository;

import com.jcore.entities.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContains(String name);

    @Query("SELECT p FROM Product p WHERE p.name LIKE :x")
    List<Product> search(@Param("x") String name);

    List<Product> findByPriceGreaterThan(Double price);


    @Query("SELECT p FROM Product p WHERE p.price > :x")
    List<Product> searchByPrice(@Param("x") Double price);

}
