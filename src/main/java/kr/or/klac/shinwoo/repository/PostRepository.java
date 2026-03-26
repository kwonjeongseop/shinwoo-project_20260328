package kr.or.klac.shinwoo.repository;

import kr.or.klac.shinwoo.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByBoardTypeAndDeletedFalseOrderByNoticeDescCreatedAtDesc(
            Post.BoardType boardType, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.boardType = :boardType AND p.deleted = false " +
           "AND (p.title LIKE %:keyword% OR p.content LIKE %:keyword%) " +
           "ORDER BY p.notice DESC, p.createdAt DESC")
    Page<Post> searchByKeyword(@Param("boardType") Post.BoardType boardType,
                               @Param("keyword") String keyword, Pageable pageable);

    List<Post> findTop5ByBoardTypeAndDeletedFalseOrderByCreatedAtDesc(Post.BoardType boardType);

    long countByBoardTypeAndDeletedFalse(Post.BoardType boardType);
}
