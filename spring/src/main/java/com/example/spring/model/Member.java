package com.example.spring.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String username; // 아이디
    private String password; // 암호화된 비밀번호

    public Member(String username, String password) {
        this.username = username;
        this.password = password;
    }
}