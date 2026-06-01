package com.colegio.sistema_escolar.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {

	@Value("${app.jwt.secret}")
	private String secret;

	@Value("${app.jwt.expiration}")
	private int expiration;

	private Key getKey() {
		return Keys.hmacShaKeyFor(secret.getBytes());
	}

	public String generarToken(String dni, String rol) {
		return Jwts.builder().setSubject(dni).claim("rol", rol).setIssuedAt(new Date())
				.setExpiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getKey(), SignatureAlgorithm.HS256).compact();
	}

	public String extraerDni(String token) {
		return parsearClaims(token).getSubject();
	}

	public String extraerRol(String token) {
		return (String) parsearClaims(token).get("rol");
	}

	public boolean esValido(String token) {
		try {

			parsearClaims(token);
			return true;

		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	private Claims parsearClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(token).getBody();
	}
}
