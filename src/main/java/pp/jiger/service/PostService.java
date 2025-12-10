package pp.jiger.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestParam;
import pp.jiger.dto.CommentRequest;
import pp.jiger.dto.CommentResponse;
import pp.jiger.dto.PostRequest;
import pp.jiger.dto.PostResponse;
import pp.jiger.entity.Comment;
import pp.jiger.entity.Post;
import pp.jiger.entity.PostLike;
import pp.jiger.entity.User;
import pp.jiger.repository.CommentRepository;
import pp.jiger.repository.PostLikeRepository;
import pp.jiger.repository.PostRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final UserService userService;

    @Transactional
    public PostResponse createPost(Long currentUserId, PostRequest request) {
        User author = userService.getUserById(currentUserId);

        Post post = Post.builder()
                .title(request.getTitle())
                .content(request.getContent())
                .author(author)
                .build();

        post = postRepository.save(post);

        return mapToResponse(post, false);
    }

    public List<PostResponse> getAllPosts(Long currentUserId, String sort) {
        User currentUser = userService.getUserById(currentUserId);
        List<Post> posts;

        switch (sort != null ? sort : "new") {
            case "top":
                posts = postRepository.findAllOrderByLikesDesc();
                break;
            case "discussed":
                posts = postRepository.findAllOrderByCommentsDesc();
                break;
            default:
                posts = postRepository.findAllByOrderByCreatedAtDesc();
        }

        return posts.stream()
                .map(post -> mapToResponse(post,
                        postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUser.getId())))
                .collect(Collectors.toList());
    }

    public List<PostResponse> searchPosts(Long currentUserId, String query) {
        User currentUser = userService.getUserById(currentUserId);
        return postRepository.findByTitleContainingIgnoreCaseOrderByCreatedAtDesc(query).stream()
                .map(post -> mapToResponse(post,
                        postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUser.getId())))
                .collect(Collectors.toList());
    }

    public List<PostResponse> getSubscriptionPosts(Long currentUserId) {
        User currentUser = userService.getUserById(currentUserId);
        List<Long> subscribedUserIds = currentUser.getSubscriptions().stream()
                .map(User::getId)
                .collect(Collectors.toList());

        if (subscribedUserIds.isEmpty()) {
            return List.of();
        }

        return postRepository.findByAuthorIdInOrderByCreatedAtDesc(subscribedUserIds).stream()
                .map(post -> mapToResponse(post,
                        postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUser.getId())))
                .collect(Collectors.toList());
    }

    public PostResponse getPostById(Long currentUserId, Long id) {
        User currentUser = userService.getUserById(currentUserId);
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        return mapToResponse(post,
                postLikeRepository.existsByPostIdAndUserId(post.getId(), currentUser.getId()));
    }

    public PostResponse getTopPost(Long currentUserId) {
        User currentUser = userService.getUserById(currentUserId);
        List<Post> topPosts = postRepository.findAllOrderByLikesDesc();

        if (topPosts.isEmpty()) {
            throw new RuntimeException("No posts found");
        }

        Post topPost = topPosts.get(0);
        return mapToResponse(topPost,
                postLikeRepository.existsByPostIdAndUserId(topPost.getId(), currentUser.getId()));
    }

    @Transactional
    public void likePost(Long currentUserId, Long postId) {
        User user = userService.getUserById(currentUserId);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (postLikeRepository.existsByPostIdAndUserId(postId, user.getId())) {
            throw new RuntimeException("Post already liked");
        }

        PostLike like = PostLike.builder()
                .post(post)
                .user(user)
                .build();

        postLikeRepository.save(like);
    }

    @Transactional
    public void unlikePost(Long currentUserId, Long postId) {
        User user = userService.getUserById(currentUserId);

        if (!postLikeRepository.existsByPostIdAndUserId(postId, user.getId())) {
            throw new RuntimeException("Post not liked");
        }

        postLikeRepository.deleteByPostIdAndUserId(postId, user.getId());
    }

    @Transactional
    public CommentResponse addComment(Long currentUserId, Long postId, CommentRequest request) {
        User author = userService.getUserById(currentUserId);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .post(post)
                .author(author)
                .build();

        comment = commentRepository.save(comment);

        return mapCommentToResponse(comment);
    }

    public List<CommentResponse> getPostComments(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtDesc(postId).stream()
                .map(this::mapCommentToResponse)
                .collect(Collectors.toList());
    }

    private PostResponse mapToResponse(Post post, boolean likedByCurrentUser) {
        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .content(post.getContent())
                .authorUsername(post.getAuthor().getUsername())
                .authorId(post.getAuthor().getId())
                .createdAt(post.getCreatedAt())
                .likesCount((long) post.getLikes().size())
                .commentsCount((long) post.getComments().size())
                .likedByCurrentUser(likedByCurrentUser)
                .shareUrl("jiger/post/" + post.getId())
                .build();
    }

    private CommentResponse mapCommentToResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorUsername(comment.getAuthor().getUsername())
                .authorId(comment.getAuthor().getId())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}