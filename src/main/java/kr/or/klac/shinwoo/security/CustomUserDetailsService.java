package kr.or.klac.shinwoo.security;

import kr.or.klac.shinwoo.entity.Member;
import kr.or.klac.shinwoo.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + userId));

        if (member.getStatus() == Member.MemberStatus.PENDING) {
            throw new UsernameNotFoundException("관리자 승인 대기 중인 계정입니다. 승인 후 로그인하세요.");
        }
        if (member.getStatus() != Member.MemberStatus.ACTIVE) {
            throw new UsernameNotFoundException("사용할 수 없는 계정입니다.");
        }

        return User.builder()
                .username(member.getUserId())
                .password(member.getPassword())
                .authorities(List.of(new SimpleGrantedAuthority(member.getRole().name())))
                .build();
    }
}
