package com.jcore.web;

import com.jcore.entities.Product;
import com.jcore.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("http://localhost:4200")
public class ProductRestService {

    @Autowired
    private ProductRepository productRepository;

    // Consulter tous les produits
    @GetMapping("/products")
    public List<Product> products() {
        return productRepository.findAll();
    }

    // Consulter un seul produit
    @GetMapping("/products/{id}")
    public Product findProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id).orElse(null);
        return product;
    }

    // Ajouter un produit
    @PostMapping("/products")
    public Product saveProduct(@RequestBody Product product) {
        return productRepository.save(product);
    }

    // Modifier un produit
    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        return productRepository.save(product);
    }

    // Supprimer un produit
    @DeleteMapping("/products/{id}")
    public void deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
    }
}