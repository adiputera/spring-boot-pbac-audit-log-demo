package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for ProductModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface ProductRepository extends JpaRepository<ProductModel, Long> {

    /**
     * Finds a product by its code.
     *
     * @param code The product code.
     * @return An Optional containing the product if found.
     */
    Optional<ProductModel> findByCode(String code);
}
