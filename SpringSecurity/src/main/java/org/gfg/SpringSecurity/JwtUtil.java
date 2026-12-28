package org.gfg.SpringSecurity;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    private String SECRET_KEY = "jdfhshjshsjjjjjdhsnsjsahdnjcjsbssj";

    private java.security.Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    public String createToken(String username){
      String token = Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis()+1000*60*10)) // valid for 10 minutes
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();


      return token;
    }

    public boolean validateToken(String token){
        try {
            Jwts.parser().setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
        }
        catch (Exception e){
           return false;
        }
        return true;
    }

    public String extractUsername(String token){
       return Jwts.parser().setSigningKey(key)
               .build()
               .parseClaimsJws(token)
               .getBody()
               .getSubject();
    }
}
