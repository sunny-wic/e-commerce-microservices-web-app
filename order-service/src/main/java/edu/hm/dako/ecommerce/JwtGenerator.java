package edu.hm.dako.ecommerce;

import io.smallrye.jwt.build.Jwt;
import org.jose4j.jwt.MalformedClaimException;
import org.jose4j.jwt.consumer.InvalidJwtException;

public class JwtGenerator {

    public static String generateToken(String email, String password) {
        return Jwt.issuer("htttp://localhost:8081")
                .upn(email)
                .sign();
    }

    public static void main(String[] args) throws InvalidJwtException, MalformedClaimException {
        String authorizationHeaderValue = generateToken("info@test.de", "kebap");
        OrderService orderService = new OrderService();
        String email = orderService.extractEmailFromJwt(authorizationHeaderValue);
        System.out.println(email);

    }
}


