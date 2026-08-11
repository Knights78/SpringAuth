package org.example.service;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.function.Function;
import javax.crypto.SecretKey;
import org.springframework.security.core.userdetails.UserDetails;

@Service
public class JwtService {
    
    public static final String SECRET = "357638792F423F4428472B4B6250655368566D597133743677397A2443264629";
    //give me a function that takes claims and returns the any type of claim we want like expiration or username 
    //tthat is why generic is used here and the function is used to extract the claim from the token
     public String extractUsername(String token)
    {
        return extractClaim(token,Claims::getSubject);
    }

    public Date extractExpiration(String token) {
    return extractClaim(token, Claims::getExpiration);
    }

    public<T> T extractClaim(String token,Function<Claims,T>claimsResolver)
    {
        final Claims claims=extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    //second part is about extracting the information from the existing token and validating it and checking if the token is valid or not
   

    public Claims extractAllClaims(String token) {
    return Jwts.parser()
            .verifyWith(getSignKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
}

    private Boolean isTokenExpired(String token)
    {
        return extractExpiration(token).before(new Date());
    }

    public Boolean validateToken(String token,UserDetails userDetails)
    {
        
        final String extractedUsername=extractUsername(token);
        return (extractedUsername.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
    public String generateToken(String username)
    {
        //with the username we are creting the token and returning it back to the user 
        Map<String,Object>claims=new HashMap<>();
        return createToken(claims,username);
    }
   private String createToken(Map<String, Object> claims, String username) {
    return Jwts.builder()
            .claims(claims)
            .subject(username)
            .issuedAt(new Date(System.currentTimeMillis()))
            .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 1))
            .signWith(getSignKey())
            .compact();
        }
     private SecretKey getSignKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }

}
