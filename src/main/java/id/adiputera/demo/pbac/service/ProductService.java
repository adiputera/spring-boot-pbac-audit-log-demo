package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.ProductDTO;
import id.adiputera.demo.pbac.model.ProductModel;
import id.adiputera.demo.pbac.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class handling Product catalog operations.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * Retrieves all products.
     *
     * @return List of ProductDTOs.
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a product by ID.
     *
     * @param id The ID of the product.
     * @return The ProductDTO.
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        ProductModel product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + id));
        return toDTO(product);
    }

    /**
     * Creates a new product.
     *
     * @param dto The product payload.
     * @return The created ProductDTO.
     */
    @Transactional
    public ProductDTO createProduct(ProductDTO dto) {
        if (productRepository.findByCode(dto.getCode()).isPresent()) {
            throw new IllegalArgumentException("Product code already exists: " + dto.getCode());
        }
        ProductModel product = ProductModel.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .imageUrl(dto.getImageUrl())
                .build();
        return toDTO(productRepository.save(product));
    }

    /**
     * Updates an existing product.
     *
     * @param id The ID of the product to update.
     * @param dto The updated product payload.
     * @return The updated ProductDTO.
     */
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO dto) {
        ProductModel product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + id));
        product.setCode(dto.getCode());
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setImageUrl(dto.getImageUrl());
        return toDTO(productRepository.save(product));
    }

    /**
     * Deletes a product by ID.
     *
     * @param id The ID of the product.
     */
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new IllegalArgumentException("Product not found with ID: " + id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Converts a ProductModel entity to ProductDTO.
     *
     * @param model The product entity.
     * @return The converted ProductDTO.
     */
    public ProductDTO toDTO(ProductModel model) {
        return ProductDTO.builder()
                .id(model.getId())
                .code(model.getCode())
                .name(model.getName())
                .description(model.getDescription())
                .price(model.getPrice())
                .imageUrl(model.getImageUrl())
                .build();
    }
}
