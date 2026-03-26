package kr.or.klac.shinwoo.service;

import kr.or.klac.shinwoo.dto.PostDto;
import kr.or.klac.shinwoo.entity.Member;
import kr.or.klac.shinwoo.entity.Post;
import kr.or.klac.shinwoo.repository.CommentRepository;
import kr.or.klac.shinwoo.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    /** 게시글 목록 */
    public Page<Post> getPostList(Post.BoardType boardType, Pageable pageable) {
        return postRepository.findByBoardTypeAndDeletedFalseOrderByNoticeDescCreatedAtDesc(boardType, pageable);
    }

    /** 게시글 검색 */
    public Page<Post> searchPosts(Post.BoardType boardType, String keyword, Pageable pageable) {
        if (keyword == null || keyword.isBlank()) {
            return getPostList(boardType, pageable);
        }
        return postRepository.searchByKeyword(boardType, keyword, pageable);
    }

    /** 게시글 상세 (조회수 증가) */
    @Transactional
    public Post getPost(Long postId) {
        Post post = postRepository.findById(postId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글입니다."));
        post.increaseViewCount();
        return post;
    }

    /** 게시글 상세 (조회수 미증가) */
    public Post getPostReadOnly(Long postId) {
        return postRepository.findById(postId)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 게시글입니다."));
    }

    /** 게시글 등록 */
    @Transactional
    public Post createPost(PostDto dto, Member author) {
        Post post = Post.builder()
                .boardType(dto.getBoardType())
                .title(dto.getTitle())
                .content(dto.getContent())
                .author(author)
                .notice(dto.isNotice())
                .secret(dto.isSecret())
                .build();
        return postRepository.save(post);
    }

    /** 게시글 수정 */
    @Transactional
    public void updatePost(Long postId, PostDto dto, Member currentMember) {
        Post post = getPostReadOnly(postId);
        checkEditPermission(post, currentMember);
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setNotice(dto.isNotice());
        post.setSecret(dto.isSecret());
    }

    /** 게시글 삭제 (소프트 삭제) */
    @Transactional
    public void deletePost(Long postId, Member currentMember) {
        Post post = getPostReadOnly(postId);
        checkEditPermission(post, currentMember);
        post.setDeleted(true);
    }

    /** 메인 최근 공지 5건 */
    public List<Post> getRecentNotices() {
        return postRepository.findTop5ByBoardTypeAndDeletedFalseOrderByCreatedAtDesc(Post.BoardType.NOTICE);
    }

    /** 메인 최근 자유게시판 5건 */
    public List<Post> getRecentFree() {
        return postRepository.findTop5ByBoardTypeAndDeletedFalseOrderByCreatedAtDesc(Post.BoardType.FREE);
    }

    private void checkEditPermission(Post post, Member member) {
        if (!member.isAdmin() && !post.getAuthor().getId().equals(member.getId())) {
            throw new IllegalStateException("수정/삭제 권한이 없습니다.");
        }
    }
}
