'use client';
import { useState } from 'react';

export default function Home() {
  const [token, setToken] = useState('');
  const [result, setResult] = useState('');

  // 1. 회원가입
  const signup = async () => {
    await fetch('http://localhost:8080/api/signup', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'user1', password: '123' }),
    });
    alert('가입 완료!');
  };

  // 2. 로그인해서 토큰 받기
  const login = async () => {
    const res = await fetch('http://localhost:8080/api/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'user1', password: '123' }),
    });
    const jwt = await res.text();
    setToken(jwt);
  };

  // 3. 토큰 들고 보호된 API 호출하기
  const getHello = async () => {
    const res = await fetch('http://localhost:8080/api/hello', {
      headers: { Authorization: `Bearer ${token}` },
    });
    setResult(await res.text());
  };

  return (
    <div style={{ padding: 20 }}>
      <button onClick={signup}>1. 회원가입</button>{' '}
      <button onClick={login}>2. 로그인 (토큰받기)</button>{' '}
      <button onClick={getHello}>3. Hello 호출</button>
      <p>발급된 토큰: {token}</p>
      <p>서버 응답: <strong>{result}</strong></p>
    </div>
  );
}