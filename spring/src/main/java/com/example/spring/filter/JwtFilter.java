package com.example.spring.filter;

import com.example.spring.util.JwtUtil;
import com.example.spring.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String auth = req.getHeader("Authorization");

        // 헤더가 "Bearer 토큰값" 형태면 검사 시작
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                String token = auth.substring(7);
                String username = jwtUtil.getUsername(token); // 토큰에서 아이디 추출
                UserDetails user = userDetailsService.loadUserByUsername(username); // DB 확인

                // 스프링 시큐리티에 "이 사람 인증됨" 도장 찍기
                var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception ignored) {
                // 토큰이 이상하면 도장 안 찍고 그냥 통과시킴 (뒤에서 403 차단됨)
            }
        }

        chain.doFilter(req, res);
    }
}