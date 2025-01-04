package edu.hm.dako.ecommerce.Services;

import edu.hm.dako.ApiClient;
import edu.hm.dako.ApiException;
import edu.hm.dako.authentication.AuthenticationServiceApi;
import edu.hm.dako.model.Problem;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jose4j.jwt.JwtClaims;
import org.jose4j.jwt.consumer.InvalidJwtException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.eclipse.microprofile.reactive.messaging.Message.LOGGER;

/**
 * Die Klasse {@code TokenValidation} bietet Methoden zur Verarbeitung und Validierung
 * von Autorisierungs-Token, die in einem HTTP-Header bereitgestellt werden.
 *
 * <p>Die Hauptfunktionalität umfasst die Validierung von JWT-Token, das Parsen von Token,
 * das Extrahieren von Claims (z. B. E-Mail-Adresse) und das Erstellen von Problem-Objekten
 * für Fehlerfälle.</p>
 *
 * <p>Die Klasse ist mit {@code @ApplicationScoped} annotiert, sodass sie im Rahmen von
 * CDI-Frameworks als Singleton verwaltet wird.</p>
 */

@ApplicationScoped
public class TokenValidation {

    /**
     * Validates the provided authorization token.
     *
     * @param authorizationHeaderValue the authorization header value containing the token
     * @return true if the token is valid, otherwise false
     */
    private void validateToken(final String authorizationHeaderValue) {
        LOGGER.info("Validate token " + authorizationHeaderValue);
        //Create new ApiClient
        ApiClient apiClient = new ApiClient();
        //set authorizationHeaderValue
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);
        //set BasePath to AuthenticationService
        apiClient.setBasePath("http://localhost:8081");
        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);
        try {
            authenticationServiceApi.validateToken();
        } catch (ApiException e) {
            LOGGER.info("Token Validation failed" + e.getMessage());
            throw new WebApplicationException(unauthorizedAccess.getTitle(),
                    Response.status(unauthorizedAccess.getStatus()).entity(unauthorizedAccess).build());
        }
    }

    /**
     * Parses a JWT token from the provided Authorization header value and extracts its claims.
     *
     * @param authorizationHeaderValue the value of the Authorization header containing the JWT token,
     *                                 typically in the format "Bearer token".
     * @return a @link JwtClaims object containing the parsed claims from the JWT token.
     * @throws InvalidJwtException if the token cannot be parsed or is invalid.
     *                             This method performs the following steps:
     *                             1. Extracts the JWT token from the Authorization header using the @code extractTokenFromAuthorizationHeaderValue method.
     *                             2. Decodes the payload (second part of the JWT token) from Base64 URL format to a JSON string.
     *                             3. Parses the JSON string into a @link JwtClaims object.
     */
    public JwtClaims parseJwtToken(String authorizationHeaderValue) throws InvalidJwtException {
        String extractedToken = extractTokenFromAuthorizationHeaderValue(authorizationHeaderValue);
        String tokenInfo = new String(Base64.getUrlDecoder().decode(extractedToken.split("\\.")[1]),
                StandardCharsets.UTF_8);
        return JwtClaims.parse(tokenInfo);
    }

    /**
     * Extracts the JWT token from the provided Authorization header value.
     *
     * @param authorizationHeaderValue the value of the Authorization header,
     *                                 typically in the format "Bearer token
     * @return the extracted token as a @link String
     * @throws WebApplicationException if the Authorization header is null or empty,
     *                                 with a 401 Unauthorized status.
     *                                 This method checks if the Authorization header starts with the prefix "Bearer".
     *                                 If present, the prefix is removed to extract the token. If no prefix is found,
     *                                 the entire value is returned as the token.
     */
    public String extractTokenFromAuthorizationHeaderValue(String authorizationHeaderValue) {
        if (authorizationHeaderValue == null || authorizationHeaderValue.isEmpty()) {
            throw new WebApplicationException(Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Authorization header is missing or empty").build());
        }
        String extractedToken = authorizationHeaderValue;
        if (authorizationHeaderValue.startsWith("Bearer")) {
            extractedToken = authorizationHeaderValue.substring("Bearer ".length());
        }
        return extractedToken;
    }

    /**
     * Extracts the email address from a JWT token provided in the Authorization header.
     *
     * @param authorizationHeaderValue the value of the Authorization header containing the JWT token,
     *                                 typically in the format "Bearer token".
     * @return the extracted email address as a @link String.
     * @throws WebApplicationException if the JWT token is invalid or cannot be parsed,
     *                                 with a 401 Unauthorized status.
     *                                 This method performs the following steps:
     *                                 1. Parses the JWT token using the {@code parseJwtToken} method.
     *                                 2. Extracts the "upn" claim, which contains the email address, from the parsed claims.
     */
    public String extractEmailFromJwt(String authorizationHeaderValue) {
        // JWT parsen
        JwtClaims claims;
        try {
            claims = parseJwtToken(authorizationHeaderValue);
        } catch (InvalidJwtException e) {
            throw new WebApplicationException(e, Response.status(401).build());
        }

        // E-Mail-Adresse aus den Claims extrahieren
        return (String) claims.getClaimValue("upn");
    }

    public Problem generateNewProblem(String title, Integer statusCode, String details, String instance) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setStatus(statusCode);
        problem.setDetail(details);
        problem.setInstance(instance);
        return problem;
    }

    /**
     * Problem object for unauthorized access.
     */
    private final Problem unauthorizedAccess = generateNewProblem(
            "Unauthorized access",
            Response.Status.UNAUTHORIZED.getStatusCode(),
            "Authorization header is missing or invalid.",
            "http://localhost:8083/"
    );
}
