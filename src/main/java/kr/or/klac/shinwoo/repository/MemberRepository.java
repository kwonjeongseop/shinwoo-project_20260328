package kr.or.klac.shinwoo.repository;

import kr.or.klac.shinwoo.entity.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByUserId(String userId);

    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);

    Page<Member> findByStatus(Member.MemberStatus status, Pageable pageable);

    @Query("SELECT m FROM Member m WHERE " +
           "(:keyword IS NULL OR m.name LIKE %:keyword% OR m.userId LIKE %:keyword% OR m.dept LIKE %:keyword%)")
    Page<Member> searchMembers(@Param("keyword") String keyword, Pageable pageable);

    long countByStatus(Member.MemberStatus status);
}
