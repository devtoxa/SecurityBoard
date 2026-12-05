package com.example.spring.controller;

import com.example.spring.model.Member;
import com.example.spring.repsitory.MemberRepository;
import com.example.spring.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MainController {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    record LoginDto(String username, String password) {}

    // 1. 회원가입
    @PostMapping("/signup")
    public String signup(@RequestBody LoginDto dto) {
        String encodedPw = passwordEncoder.encode(dto.password());
        memberRepository.save(new Member(dto.username(), encodedPw));
        return "가입 성공";
    }

    // 2. 로그인 -> 성공 시 JWT 토큰 문자열 반환
    @PostMapping("/login")
    public String login(@RequestBody LoginDto dto) {
        Member member = memberRepository.findByUsername(dto.username())
                .orElseThrow(() -> new RuntimeException("아이디 없음"));

        if (!passwordEncoder.matches(dto.password(), member.getPassword())) {
            throw new RuntimeException("비밀번호 틀림");
        }

        return jwtUtil.createToken(member.getUsername());
    }

    // 3. 로그인한 사람만 볼 수 있는 테스트 API
    @GetMapping("/hello")
    public String hello(Authentication auth) {
        return "안녕하세요, " + auth.getName() + "님!";
    }
}