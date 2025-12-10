package pp.jiger.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pp.jiger.dto.CommentRequest;
import pp.jiger.dto.CommentResponse;
import pp.jiger.dto.PostRequest;
import pp.jiger.dto.PostResponse;
import pp.jiger.service.PostService;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Posts", description = "Endpoints for forum posts, likes, and comments management")
public class PostController {

    private final PostService postService;

    @PostMapping
    @Operation(summary = "Create post",
            description = "Creates new forum post. All authenticated users can create posts.")
    public ResponseEntity<PostResponse> createPost(@Valid @RequestBody PostRequest request,
                                                   @RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.createPost(currentUserId, request));
    }

    @GetMapping
    @Operation(summary = "Get all posts with sorting",
            description = "Retrieves all posts with optional sorting: 'new' (default, by date), 'top' (by likes), 'discussed' (by comments count).")
    public ResponseEntity<List<PostResponse>> getAllPosts(
            @Parameter(description = "Sort type: new, top, or discussed")
            @RequestParam(required = false, defaultValue = "new") String sort,
            @RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.getAllPosts(currentUserId, sort));
    }

    @GetMapping("/search")
    @Operation(summary = "Search posts by title",
            description = "Searches posts by title (case-insensitive partial match).")
    public ResponseEntity<List<PostResponse>> searchPosts(
            @Parameter(description = "Search query for post title")
            @RequestParam String query,
            @RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.searchPosts(currentUserId, query));
    }

    @GetMapping("/subscriptions")
    @Operation(summary = "Get posts from subscriptions",
            description = "Retrieves posts only from users that current user is subscribed to.")
    public ResponseEntity<List<PostResponse>> getSubscriptionPosts(@RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.getSubscriptionPosts(currentUserId));
    }

    @GetMapping("/top")
    @Operation(summary = "Get top post",
            description = "Retrieves the most liked post (for popular section).")
    public ResponseEntity<PostResponse> getTopPost(@RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.getTopPost(currentUserId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get post by ID",
            description = "Retrieves specific post with full details including likes and comments count.")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long id,
                                                    @RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.getPostById(currentUserId, id));
    }

    @PostMapping("/{id}/like")
    @Operation(summary = "Like post",
            description = "Adds like to post. User can like a post only once.")
    public ResponseEntity<Void> likePost(@PathVariable Long id,
                                         @RequestParam Long currentUserId) {
        postService.likePost(currentUserId, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/unlike")
    @Operation(summary = "Unlike post",
            description = "Removes like from post.")
    public ResponseEntity<Void> unlikePost(@PathVariable Long id,
                                           @RequestParam Long currentUserId) {
        postService.unlikePost(currentUserId, id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/comments")
    @Operation(summary = "Add comment to post",
            description = "Creates new comment on the specified post.")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request,
            @RequestParam Long currentUserId) {
        return ResponseEntity.ok(postService.addComment(currentUserId, id, request));
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Get post comments",
            description = "Retrieves all comments for specified post, sorted by creation date (newest first).")
    public ResponseEntity<List<CommentResponse>> getPostComments(@PathVariable Long id) {
        return ResponseEntity.ok(postService.getPostComments(id));
    }
}
