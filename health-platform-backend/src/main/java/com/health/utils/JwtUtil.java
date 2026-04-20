package com.health.utils;

import com.health.entity.User;
import com.health.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Optional;
import java.util.function.Function;

/**
 * @Author: 黄日盛
 * @ClassName: JwtUtil
 * @Description: JwtUtil工具类
 * @Date: 2025-03-18 19:20
 * @Version: 1.0
 */
@Component
public class JwtUtil {
   /* private static final String SECRET_KEY = "";
    private static final long EXPIRATION_TIME = 86400000; //  604800000 7天*/
    // private static final long EXPIRATION_TIME = 86400000; // 原24小时
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;
    @Autowired
    UserRepository userRepository;

    // 生成 Token（用于普通用户登录：根据手机号查用户表，存在则生成）
    public String generateToken(String phone) {
        // 查询通过phone有没有这个用户，返回一个userOptional对象
        Optional<User> userOptional = userRepository.findByPhone(phone);
        // 如果用户存在，生成 Token
        if (userOptional.isPresent()) { // 改成了 isPresent()，表示"用户存在"
            // 获取这个userOptional里的用户，存放到user中
            User user = userOptional.get();
            return Jwts.builder()
                    .setSubject(phone)
                    .claim("userId", user.getId()) // 用户ID
                    .claim("nickname", user.getNickname()) // 用户昵称
                    .claim("avatar", user.getAvatar()) // 用户头像
                    .setIssuedAt(new Date())
                    .setExpiration(new Date(System.currentTimeMillis() + expiration))
                    .signWith(SignatureAlgorithm.HS512, secret)
                    .compact();
        }else {
            throw new RuntimeException("用户不存在");
        }
    }

    /**
     * 生成管理员 Token（不查用户表，仅根据管理员信息生成，避免管理员手机号不在用户表时登录 500）
     */
    public String generateAdminToken(String phone, Long adminId, String nickname, String avatar) {
        return Jwts.builder()
                .setSubject(phone)
                .claim("userId", adminId != null ? adminId : 0L)
                .claim("nickname", nickname != null ? nickname : "")
                .claim("avatar", avatar != null ? avatar : "")
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }


    // 解析 Token
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    public String getPhoneFromToken(String token) {
        return getClaimFromToken(token,  claims -> claims.get("phone", String.class));
    }
    public String getNicknameFromToken(String token) {
        return getClaimFromToken(token, claims -> claims.get("nickname", String.class));
    }

    // 解析Token 获取用户的信息，id，nickname，avatar
    public User getUserFromToken(String token){
        Claims claims = getClaimsFromToken(token);
        return new User(
                claims.getSubject(),// phone
                claims.get("userId",Long.class),
                claims.get("nickname",String.class),
                claims.get("avatar",String.class)
        );
    }

    // 判断token是存在或有效
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(secret).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Date getExpirationDateFromToken(String token) {
        return getClaimsFromToken(token).getExpiration();
    }

    public Date getIssuedAtDateFromToken(String token) {
        return getClaimsFromToken(token).getIssuedAt();
    }

    private Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(secret)
                .parseClaimsJws(token)
                .getBody();
    }

    private <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
}