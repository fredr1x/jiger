package pp.jiger.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pp.jiger.dto.ArticleRequest;
import pp.jiger.dto.ArticleResponse;
import pp.jiger.entity.ArticleType;
import pp.jiger.service.ArticleService;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Articles", description = "Endpoints for workout plans and nutrition plans management")
public class ArticleController {

    private final ArticleService articleService;

    @PostMapping
    @Operation(summary = "Create article (Admin only)",
            description = "Creates new article (workout plan or nutrition plan). Only admins can create articles.")
    public ResponseEntity<ArticleResponse> createArticle(@Valid @RequestBody ArticleRequest request,
                                                         @RequestParam Long currentUserId) {
        return ResponseEntity.ok(articleService.createArticle(currentUserId, request));
    }

    @GetMapping
    @Operation(summary = "Get all articles",
            description = "Retrieves all articles (both workout and nutrition plans) sorted by creation date.")
    public ResponseEntity<List<ArticleResponse>> getAllArticles(@RequestParam Long currentUserId) {
        return ResponseEntity.ok(articleService.getAllArticles(currentUserId));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get articles by type",
            description = "Retrieves articles filtered by type (WORKOUT_PLAN or NUTRITION_PLAN).")
    public ResponseEntity<List<ArticleResponse>> getArticlesByType(@PathVariable ArticleType type,
                                                                   @RequestParam Long currentUserId) {
        return ResponseEntity.ok(articleService.getArticlesByType(currentUserId, type));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get article by ID",
            description = "Retrieves specific article with full content.")
    public ResponseEntity<ArticleResponse> getArticleById(@PathVariable Long id,
                                                          @RequestParam Long currentUserId) {
        return ResponseEntity.ok(articleService.getArticleById(currentUserId, id));
    }

    @PostMapping("/{id}/save")
    @Operation(summary = "Save article to profile",
            description = "Adds article to user's saved articles collection.")
    public ResponseEntity<Void> saveArticle(@PathVariable Long id,
                                            @RequestParam Long currentUserId) {
        articleService.saveArticle(currentUserId, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/unsave")
    @Operation(summary = "Remove article from profile",
            description = "Removes article from user's saved articles collection.")
    public ResponseEntity<Void> unsaveArticle(@PathVariable Long id,
                                              @RequestParam Long currentUserId) {
        articleService.unsaveArticle(currentUserId, id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/saved")
    @Operation(summary = "Get saved articles",
            description = "Retrieves all articles saved by current user.")
    public ResponseEntity<List<ArticleResponse>> getSavedArticles(@RequestParam Long currentUserId) {
        return ResponseEntity.ok(articleService.getSavedArticles(currentUserId));
    }
}
