package com.iiitb.inventorymanagement.service;

import com.iiitb.inventorymanagement.dto.ProductDTO;
import com.iiitb.inventorymanagement.exception.DuplicateResourceException;
import com.iiitb.inventorymanagement.exception.ResourceNotFoundException;
import com.iiitb.inventorymanagement.model.Product;
import com.iiitb.inventorymanagement.repository.ProductRepository;
import com.iiitb.inventorymanagement.util.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        log.info("Creating new product with SKU: {}", productDTO.getSku());

        // Validate SKU
        if (!ValidationUtils.isValidSKU(productDTO.getSku())) {
            throw new IllegalArgumentException("Invalid SKU format");
        }

        // Check for duplicate SKU
        if (productRepository.existsBySku(productDTO.getSku())) {
            throw new DuplicateResourceException("Product with SKU " + productDTO.getSku() + " already exists");
        }

        // Validate price
        if (!ValidationUtils.isValidPrice(productDTO.getPrice())) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        // Validate quantity
        if (!ValidationUtils.isValidQuantity(productDTO.getQuantity())) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Product product = mapToEntity(productDTO);
        Product savedProduct = productRepository.save(product);

        log.info("Product created successfully with ID: {}", savedProduct.getId());
        return mapToDTO(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        log.info("Fetching product with ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        return mapToDTO(product);
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductBySku(String sku) {
        log.info("Fetching product with SKU: {}", sku);
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        return mapToDTO(product);
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        log.info("Fetching all products");
        return productRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsByCategory(String category) {
        log.info("Fetching products by category: {}", category);
        return productRepository.findByCategory(category).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getActiveProducts() {
        log.info("Fetching active products");
        return productRepository.findByStatus(Product.ProductStatus.ACTIVE).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsNeedingReorder() {
        log.info("Fetching products needing reorder");
        return productRepository.findProductsNeedingReorder().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> searchProducts(String searchTerm) {
        log.info("Searching products with term: {}", searchTerm);
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.searchProducts(searchTerm).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        log.info("Updating product with ID: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        // Check if SKU is being changed and if new SKU already exists
        if (!existingProduct.getSku().equals(productDTO.getSku())) {
            if (productRepository.existsBySku(productDTO.getSku())) {
                throw new DuplicateResourceException("Product with SKU " + productDTO.getSku() + " already exists");
            }
        }

        // Validate price
        if (!ValidationUtils.isValidPrice(productDTO.getPrice())) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }

        // Update fields
        existingProduct.setName(productDTO.getName());
        existingProduct.setSku(productDTO.getSku());
        existingProduct.setDescription(productDTO.getDescription());
        existingProduct.setPrice(productDTO.getPrice());
        existingProduct.setQuantity(productDTO.getQuantity());
        existingProduct.setReorderLevel(productDTO.getReorderLevel());
        existingProduct.setCategory(productDTO.getCategory());

        if (productDTO.getStatus() != null) {
            existingProduct.setStatus(productDTO.getStatus());
        }

        Product updatedProduct = productRepository.save(existingProduct);
        log.info("Product updated successfully with ID: {}", updatedProduct.getId());
        return mapToDTO(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        log.info("Deleting product with ID: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        // Soft delete - mark as discontinued instead of actual deletion
        product.setStatus(Product.ProductStatus.DISCONTINUED);
        productRepository.save(product);

        log.info("Product marked as discontinued with ID: {}", id);
    }

    @Transactional
    public ProductDTO updateStock(Long id, Integer quantity) {
        log.info("Updating stock for product ID: {} with quantity: {}", id, quantity);

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be null or negative");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setQuantity(quantity);
        Product updatedProduct = productRepository.save(product);

        log.info("Stock updated successfully for product ID: {}", id);
        return mapToDTO(updatedProduct);
    }

    @Transactional
    public ProductDTO adjustStock(Long id, Integer adjustment, boolean isAddition) {
        log.info("Adjusting stock for product ID: {} by {} (addition: {})", id, adjustment, isAddition);

        if (adjustment == null || adjustment <= 0) {
            throw new IllegalArgumentException("Adjustment must be positive");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        int newQuantity;
        if (isAddition) {
            newQuantity = product.getQuantity() + adjustment;
        } else {
            newQuantity = product.getQuantity() - adjustment;
            if (newQuantity < 0) {
                throw new IllegalArgumentException("Insufficient stock. Current: " + product.getQuantity() + ", Requested: " + adjustment);
            }
        }

        product.setQuantity(newQuantity);
        Product updatedProduct = productRepository.save(product);

        log.info("Stock adjusted successfully for product ID: {}. New quantity: {}", id, newQuantity);
        return mapToDTO(updatedProduct);
    }

    @Transactional
    public ProductDTO updateProductStatus(Long id, Product.ProductStatus status) {
        log.info("Updating status for product ID: {} to {}", id, status);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));

        product.setStatus(status);
        Product updatedProduct = productRepository.save(product);

        log.info("Status updated successfully for product ID: {}", id);
        return mapToDTO(updatedProduct);
    }

    public boolean isStockAvailable(Long productId, Integer requiredQuantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        return product.getQuantity() >= requiredQuantity &&
                product.getStatus() == Product.ProductStatus.ACTIVE;
    }

    public boolean needsReorder(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        return product.getQuantity() <= product.getReorderLevel() &&
                product.getStatus() == Product.ProductStatus.ACTIVE;
    }

    // Helper methods for mapping
    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .sku(product.getSku())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .reorderLevel(product.getReorderLevel())
                .status(product.getStatus())
                .category(product.getCategory())
                .needsReorder(product.getQuantity() <= product.getReorderLevel())
                .build();
    }

    private Product mapToEntity(ProductDTO dto) {
        return Product.builder()
                .name(dto.getName())
                .sku(dto.getSku())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .reorderLevel(dto.getReorderLevel())
                .status(dto.getStatus() != null ? dto.getStatus() : Product.ProductStatus.ACTIVE)
                .category(dto.getCategory())
                .build();
    }
}