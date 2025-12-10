package pp.jiger.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pp.jiger.entity.Article;
import pp.jiger.entity.ArticleType;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    List<Article> findByTypeOrderByCreatedAtDesc(ArticleType type);
    List<Article> findAllByOrderByCreatedAtDesc();
}