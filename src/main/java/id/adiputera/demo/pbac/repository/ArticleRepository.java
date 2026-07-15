package id.adiputera.demo.pbac.repository;

import id.adiputera.demo.pbac.model.ArticleModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * JPA repository for ArticleModel entities.
 *
 * @author Yusuf F. Adiputera
 */
@Repository
public interface ArticleRepository extends JpaRepository<ArticleModel, Long> {

    /**
     * Finds an article by its slug.
     *
     * @param slug The article slug.
     * @return An Optional containing the article if found.
     */
    Optional<ArticleModel> findBySlug(String slug);
}
