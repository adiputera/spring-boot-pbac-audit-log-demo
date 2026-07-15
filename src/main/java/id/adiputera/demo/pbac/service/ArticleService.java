package id.adiputera.demo.pbac.service;

import id.adiputera.demo.pbac.dto.ArticleDTO;
import id.adiputera.demo.pbac.model.ArticleModel;
import id.adiputera.demo.pbac.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class handling Article content operations.
 *
 * @author Yusuf F. Adiputera
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleService {

    private final ArticleRepository articleRepository;

    /**
     * Retrieves all articles.
     *
     * @return List of ArticleDTOs.
     */
    @Transactional(readOnly = true)
    public List<ArticleDTO> getAllArticles() {
        return articleRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves an article by ID.
     *
     * @param id The ID of the article.
     * @return The ArticleDTO.
     */
    @Transactional(readOnly = true)
    public ArticleDTO getArticleById(Long id) {
        ArticleModel article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found with ID: " + id));
        return toDTO(article);
    }

    /**
     * Creates a new article.
     *
     * @param dto The article payload.
     * @return The created ArticleDTO.
     */
    @Transactional
    public ArticleDTO createArticle(ArticleDTO dto) {
        if (articleRepository.findBySlug(dto.getSlug()).isPresent()) {
            throw new IllegalArgumentException("Article slug already exists: " + dto.getSlug());
        }
        ArticleModel article = ArticleModel.builder()
                .title(dto.getTitle())
                .slug(dto.getSlug())
                .content(dto.getContent())
                .author(dto.getAuthor())
                .build();
        return toDTO(articleRepository.save(article));
    }

    /**
     * Updates an existing article.
     *
     * @param id The ID of the article to update.
     * @param dto The updated article payload.
     * @return The updated ArticleDTO.
     */
    @Transactional
    public ArticleDTO updateArticle(Long id, ArticleDTO dto) {
        ArticleModel article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found with ID: " + id));
        article.setTitle(dto.getTitle());
        article.setSlug(dto.getSlug());
        article.setContent(dto.getContent());
        article.setAuthor(dto.getAuthor());
        return toDTO(articleRepository.save(article));
    }

    /**
     * Deletes an article by ID.
     *
     * @param id The ID of the article.
     */
    @Transactional
    public void deleteArticle(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new IllegalArgumentException("Article not found with ID: " + id);
        }
        articleRepository.deleteById(id);
    }

    /**
     * Converts an ArticleModel entity to ArticleDTO.
     *
     * @param model The article entity.
     * @return The converted ArticleDTO.
     */
    public ArticleDTO toDTO(ArticleModel model) {
        return ArticleDTO.builder()
                .id(model.getId())
                .title(model.getTitle())
                .slug(model.getSlug())
                .content(model.getContent())
                .author(model.getAuthor())
                .build();
    }
}
