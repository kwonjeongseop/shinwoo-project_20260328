package kr.or.klac.shinwoo.service;

import kr.or.klac.shinwoo.dto.MemberJoinDto;
import kr.or.klac.shinwoo.entity.Member;
import kr.or.klac.shinwoo.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    /** 회원가입 */
    @Transactional
    public Member join(MemberJoinDto dto) {
        if (memberRepository.existsByUserId(dto.getUserId())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        if (memberRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        Member member = Member.builder()
                .userId(dto.getUserId())
                .password(passwordEncoder.encode(dto.getPassword()))
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .dept(dto.getDept())
                .position(dto.getPosition())
                .joinYear(dto.getJoinYear())
                .role(Member.Role.ROLE_USER)
                .status(Member.MemberStatus.PENDING)  // 관리자 승인 필요
                .build();

        return memberRepository.save(member);
    }

    /** 아이디 중복 확인 */
    public boolean isUserIdAvailable(String userId) {
        return !memberRepository.existsByUserId(userId);
    }

    /** 이메일 중복 확인 */
    public boolean isEmailAvailable(String email) {
        return !memberRepository.existsByEmail(email);
    }

    /** 회원 조회 (userId) */
    public Optional<Member> findByUserId(String userId) {
        return memberRepository.findByUserId(userId);
    }

    /** 회원 조회 (id) */
    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }

    /** 회원 목록 (관리자) */
    public Page<Member> findAll(Pageable pageable) {
        return memberRepository.findAll(pageable);
    }

    /** 회원 검색 (관리자) */
    public Page<Member> searchMembers(String keyword, Pageable pageable) {
        return memberRepository.searchMembers(keyword, pageable);
    }

    /** 승인 대기 회원 목록 */
    public Page<Member> findPendingMembers(Pageable pageable) {
        return memberRepository.findByStatus(Member.MemberStatus.PENDING, pageable);
    }

    /** 회원 승인 (관리자) */
    @Transactional
    public void approveMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        member.setStatus(Member.MemberStatus.ACTIVE);
        log.info("회원 승인: {}", member.getUserId());
    }

    /** 회원 비활성화 (관리자) */
    @Transactional
    public void deactivateMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        member.setStatus(Member.MemberStatus.INACTIVE);
    }

    /** 회원 정보 수정 */
    @Transactional
    public void updateMember(Long memberId, MemberJoinDto dto) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다."));
        member.setName(dto.getName());
        member.setEmail(dto.getEmail());
        member.setPhone(dto.getPhone());
        member.setDept(dto.getDept());
        member.setPosition(dto.getPosition());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            member.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
    }

    /** 통계 */
    public long countTotal() { return memberRepository.count(); }
    public long countPending() { return memberRepository.countByStatus(Member.MemberStatus.PENDING); }
    public long countActive()  { return memberRepository.countByStatus(Member.MemberStatus.ACTIVE); }
}
