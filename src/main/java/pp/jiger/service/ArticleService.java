package pp.jiger.service;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pp.jiger.dto.ArticleRequest;
import pp.jiger.dto.ArticleResponse;
import pp.jiger.entity.Article;
import pp.jiger.entity.ArticleType;
import pp.jiger.entity.User;
import pp.jiger.repository.ArticleRepository;
import pp.jiger.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final UserService userService;
    private final UserRepository userRepository;

    @Transactional
    public ArticleResponse createArticle(Long currentUserId, ArticleRequest request) {
        User author = userService.getUserById(currentUserId);

        Article article = Article.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .type(request.getType())
                .author(author)
                .build();

        article = articleRepository.save(article);

        return mapToResponse(article, false);
    }

    public List<ArticleResponse> getAllArticles(Long currentUserId) {
        User currentUser = userService.getUserById(currentUserId);
        return articleRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(article -> mapToResponse(article, currentUser.getSavedArticles().contains(article)))
                .collect(Collectors.toList());
    }

    public List<ArticleResponse> getArticlesByType(Long currentUserId, ArticleType type) {
        User currentUser = userService.getUserById(currentUserId);
        return articleRepository.findByTypeOrderByCreatedAtDesc(type).stream()
                .map(article -> mapToResponse(article, currentUser.getSavedArticles().contains(article)))
                .collect(Collectors.toList());
    }

    public ArticleResponse getArticleById(Long currentUserId, Long id) {
        User currentUser = userService.getUserById(currentUserId);
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        return mapToResponse(article, currentUser.getSavedArticles().contains(article));
    }

    @Transactional
    public void saveArticle(Long currentUserId, Long articleId) {
        User user = userService.getUserById(currentUserId);
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        user.getSavedArticles().add(article);
    }

    @Transactional
    public void unsaveArticle(Long currentUserId, Long articleId) {
        User user = userService.getUserById(currentUserId);
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        user.getSavedArticles().remove(article);
    }

    public List<ArticleResponse> getSavedArticles(Long currentUserId) {
        User currentUser = userService.getUserById(currentUserId);
        return currentUser.getSavedArticles().stream()
                .map(article -> mapToResponse(article, true))
                .collect(Collectors.toList());
    }

    private ArticleResponse mapToResponse(Article article, boolean saved) {
        return ArticleResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .type(article.getType())
                .authorUsername(article.getAuthor().getUsername())
                .authorId(article.getAuthor().getId())
                .createdAt(article.getCreatedAt())
                .saved(saved)
                .build();
    }
}