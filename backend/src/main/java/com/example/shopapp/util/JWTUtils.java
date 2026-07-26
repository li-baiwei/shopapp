package com.example.shopapp.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.interfaces.DecodedJWT;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class JWTUtils {

    private static final String SECRET = "1q2e3e4r5t!";

    public static String createToken(Integer userId, String username) {
        Map<String, Object> header = new HashMap<>();
        header.put("alg", "HS256");
        header.put("typ", "JWT");
        try {
            return JWT.create()
                    .withHeader(header)
                    .withClaim("userId", userId)
                    .withClaim("username", username)
                    .withIssuedAt(new Date())
                    .withExpiresAt(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 7))
                    .sign(Algorithm.HMAC256(SECRET));
        } catch (Exception e) {
            throw new RuntimeException("生成Token失败", e);
        }
    }

    public static DecodedJWT Verify(String token) {
        if (token == null || token.isEmpty()) return null;
        try {
            Algorithm algorithm = Algorithm.HMAC256(SECRET);
            JWTVerifier verifier = JWT.require(algorithm).build();
            return verifier.verify(token);
        } catch (JWTVerificationException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    public static Integer getTokenUserInfo(String token) {
        if (token == null || token.isEmpty()) return null;
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getClaim("userId").asInt();
        } catch (Exception e) {
            return null;
        }
    }

    public static Date getExpireTime(String token) {
        if (token == null || token.isEmpty()) return null;
        try {
            DecodedJWT jwt = JWT.decode(token);
            return jwt.getExpiresAt();
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isJwtExpired(String token) {
        try {
            DecodedJWT jwt = Verify(token);
            if (jwt == null) return true;
            Date expireTime = jwt.getExpiresAt();
            if (expireTime == null) return false;
            return expireTime.before(new Date());
        } catch (TokenExpiredException e) {
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}
