package pp.jiger.dto;


import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class PostResponse {
    private Long id;
    private String title;
    private String content;
    private String authorUsername;
    private Long authorId;
    private LocalDateTime createdAt;
    private Long likesCount;
    private Long commentsCount;
    private boolean likedByCurrentUser;
    private String shareUrl;
}