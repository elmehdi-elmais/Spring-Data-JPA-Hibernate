package com.jcore;

import com.jcore.entities.Product;
import com.jcore.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
@SpringBootApplication
public class AppApplication implements CommandLineRunner {

    @Autowired
    ProductRepository productRepository;

    public static void main(String[] args) {

        SpringApplication.run(AppApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        productRepository.save(new Product(null, "Computer", 4300D, 10, true));
        productRepository.save(new Product(null, "Printer", 3000D, 5, false));
        productRepository.save(new Product(null, "Smart phone", 2000D, 34, false));

        List<Product> products = productRepository.findAll();
        products.forEach(System.out::println);

        Product product = productRepository.findById(Long.valueOf(1)).get();
        System.out.println("****************************************");
        System.out.println(product.getId());
        System.out.println(product.getName());
        System.out.println(product.getQuantity());
        System.out.println("****************************************");
        List<Product> productList1 = productRepository.findByNameContains("C");
        productList1.forEach(p -> System.out.println(p.getName()));


        List<Product> productList2 = productRepository.search("%C%");
        productList2.forEach(p -> System.out.println(p.getName()));


        List<Product> productList3 = productRepository.findByPriceGreaterThan(2500D);
        productList3.forEach(p -> System.out.println(p.getName()));


        List<Product> productList4 = productRepository.searchByPrice(2500D);
        productList4.forEach(p -> System.out.println(p.getName()));


    }
}