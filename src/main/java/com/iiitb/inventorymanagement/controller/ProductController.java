package com.iiitb.inventorymanagement.controller;

import com.iiitb.inventorymanagement.dto.ProductDTO;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(@Valid @RequestBody ProductDTO productDTO) {
        log.info("REST request to create product: {}", productDTO.getName());
        ProductDTO createdProduct = productService.createProduct(productDTO);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        log.info("REST request to get product by ID: {}", id);
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<ProductDTO> getProductBySku(@PathVariable String sku) {
        log.info("REST request to get product by SKU: {}", sku);
        ProductDTO product = productService.getProductBySku(sku);
        return ResponseEntity.ok(product);
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        log.info("REST request to get all products");
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(@PathVariable String category) {
        log.info("REST request to get products by category: {}", category);
        List<ProductDTO> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/active")
    public ResponseEntity<List<ProductDTO>> getActiveProducts() {
        log.info("REST request to get active products");
        List<ProductDTO> products = productService.getActiveProducts();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/reorder")
    public ResponseEntity<List<ProductDTO>> getProductsNeedingReorder() {
        log.info("REST request to get products needing reorder");
        List<ProductDTO> products = productService.getProductsNeedingReorder();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDTO>> searchProducts(@RequestParam String term) {
        log.info("REST request to search products with term: {}", term);
        List<ProductDTO> products = productService.searchProducts(term);
        return ResponseEntity.ok(products);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO productDTO) {
        log.info("REST request to update product with ID: {}", id);
        ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
        return ResponseEntity.ok(updatedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        log.info("REST request to delete product with ID: {}", id);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductDTO> updateStock(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        log.info("REST request to update stock for product ID: {} to quantity: {}", id, quantity);
        ProductDTO updatedProduct = productService.updateStock(id, quantity);
        return ResponseEntity.ok(updatedProduct);
    }

    @PatchMapping("/{id}/adjust-stock")
    public ResponseEntity<ProductDTO> adjustStock(
            @PathVariable Long id,
            @RequestParam Integer adjustment,
            @RequestParam boolean isAddition) {
        log.info("REST request to adjust stock for product ID: {} by {} (addition: {})",
                id, adjustment, isAddition);
        ProductDTO updatedProduct = productService.adjustStock(id, adjustment, isAddition);
        return ResponseEntity.ok(updatedProduct);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam Product.ProductStatus status) {
        log.info("REST request to update status for product ID: {} to {}", id, status);
        ProductDTO updatedProduct = productService.updateProductStatus(id, status);
        return ResponseEntity.ok(updatedProduct);
    }

    @GetMapping("/{id}/stock-available")
    public ResponseEntity<Boolean> isStockAvailable(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        log.info("REST request to check stock availability for product ID: {}, quantity: {}", id, quantity);
        boolean available = productService.isStockAvailable(id, quantity);
        return ResponseEntity.ok(available);
    }

    @GetMapping("/{id}/needs-reorder")
    public ResponseEntity<Boolean> needsReorder(@PathVariable Long id) {
        log.info("REST request to check if product ID: {} needs reorder", id);
        boolean needsReorder = productService.needsReorder(id);
        return ResponseEntity.ok(needsReorder);
    }
}