package edu.hm.dako.ecommerce;

import edu.hm.dako.AuthenticationServiceApi;
import edu.hm.dako.model.LoginResultData;
import edu.hm.dako.model.LoginInfo;
import edu.hm.dako.model.Problem;
import edu.hm.dako.model.UserData;
import io.smallrye.jwt.auth.principal.DefaultJWTParser;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import io.smallrye.jwt.build.Jwt;
import io.smallrye.jwt.util.KeyUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.time.Instant;
import java.util.logging.Logger;

/**
 * This class implements the REST endpoints described in the
 * src/main/resources/authentication-openapi.yaml Open API specification.
 */

@ApplicationScoped
@Transactional
public class AuthenticationService implements AuthenticationServiceApi {

    private static final Logger LOGGER = Logger
            .getLogger(AuthenticationService.class.getName());

    // Injection for accessing database service
    @Inject
    private DBService dbService;

    /**
     * This method is used for authenticating a user via login with the user's login information.
     * If successful a token is generated and signed.
     *
     * @param loginInfo                the user's login information: an email and a password.
     * @param authorizationHeaderValue the authorization Header is not used for this method.
     * @return LoginResultData containing the token.
     * @throws WebApplicationException if the login information is invalid.
     */
    @Override
    public LoginResultData login(final LoginInfo loginInfo, String authorizationHeaderValue) {
        // checking if LoginInfo is valid
        if (checkIfLoginInfoIsValid(loginInfo)) {
            LOGGER.info("User password was valid, generating token and UserData");

            // if LoginInfo is valid, create new LoginResultData
            LoginResultData loginResultData = new LoginResultData();

            // create new UserData and set values from UserEntity
            UserData userData = new UserData();
            userData.setId(loginInfo.getEmail());
            userData.setEmail(loginInfo.getEmail());
            userData.setAccessLevel(dbService.getUserEntity(loginInfo.getEmail()).getRole());

            // generate new token with email and access level
            String token =
                    Jwt.issuer("http://localhost:8081/")
                            .upn(userData.getId())
                            .claim("access_level", userData.getAccessLevel())
                            .expiresIn(1800)
                            .sign();

            // set token and UserData in LoginResultData and return LoginResultData
            loginResultData.setAccessToken(token);
            loginResultData.setUser(userData);

            LOGGER.info("Token and UserData generated successfully. Returning LoginResultData and logging in.");

            return loginResultData;

            // if LoginInfo is not valid throw WebApplicationException with Problem object
        } else {
            // creating new Problem object
            LOGGER.info("User LoginInfo check was not valid, login not successful");

            Problem unauthorized = generateNewProblem("Login process failed", Response.Status.UNAUTHORIZED.getStatusCode(),
                    "The provided login information is incorrect.", "http://localhost:8081/");

            throw new WebApplicationException(unauthorized.getTitle(),
                    Response.status(unauthorized.getStatus()).entity(unauthorized).build());
        }
    }

    /**
     * This method is used for registering a new user in the database.
     *
     * @param loginInfo                the login information provided by the user, email address and password chosen by the user.
     * @param authorizationHeaderValue authorizationHeaderValue the authorization Header is not used for this method.
     * @throws WebApplicationException if the provided email address is invalid or already in use.
     */
    @Override
    public void register(final LoginInfo loginInfo, String authorizationHeaderValue) {
        // hashing user password first
        String hashedPassword = HashUtil.getPasswordHash(loginInfo.getPassword());

        String email = loginInfo.getEmail();
        // check if provided email really is an email address, if not throw a WebApplicationException with Problem object
        LOGGER.info("Checking if valid email address was provided for registration");
        if (!email.contains("@")) {
            LOGGER.info("Email address does not contain @ " + email);
            //creating new Problem object
            Problem incorrectEmail = generateNewProblem("Provided email address incorrect", Response.Status.BAD_REQUEST.getStatusCode(),
                    "The provided information is not an email address, please try again.", "http://localhost:8081/");

            throw new WebApplicationException(incorrectEmail.getTitle(),
                    Response.status(incorrectEmail.getStatus()).entity(incorrectEmail).build());
        }
        LOGGER.info("provided email address contained @ " + email);

        LOGGER.info("Checking DB if user with provided email address already exists");
        // checks database if userEntity with the provided email already exists
        UserEntity userEntity = dbService.getAllUserEntitiesFromDB().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null);

        // if there is no user with provided email yet create new UserEntity
        if (userEntity == null) {
            LOGGER.info("No User in DB with provided email address, creating new user.");
            dbService.createUserEntity(email, hashedPassword, 1);
        }
        // if email is already in use throw WebApplicationException with Problem object
        else {
            LOGGER.info("User with provided email address already exists in DB");
            //creating new Problem object
            Problem emailAlreadyUsed = generateNewProblem("Email already in use", Response.Status.BAD_REQUEST.getStatusCode(),
                    "The provided email address was already used for a registration, please try a different one.", "http://localhost:8081/");

            throw new WebApplicationException(emailAlreadyUsed.getTitle(),
                    Response.status(emailAlreadyUsed.getStatus()).entity(emailAlreadyUsed).build());
        }
    }

    /**
     * This method is used for checking if the token provided is valid or not.
     *
     * @param authorizationHeaderValue the token that needs to be validated by the method.
     */
    @Override
    public void validateToken(final String authorizationHeaderValue) {
        // checking if token format is correct
        LOGGER.info("Checking token format: " + authorizationHeaderValue);
        if (authorizationHeaderValue != null && authorizationHeaderValue.startsWith("Bearer ")) {
            LOGGER.info("Token format correct, extracting token now");
            //extracting token
            String extractToken = authorizationHeaderValue.substring(7);
            LOGGER.info("Token successfully extracted: " + extractToken);
            // checking token validation with PublicKey
            verifyToken(extractToken);
        }
        // if token format is not correct throws WebApplicationException
        else {
            LOGGER.info("Token could not be validated due to formatting or value: " + authorizationHeaderValue);
            Problem invalidToken = generateNewProblem("Validating token failed", Response.Status.UNAUTHORIZED.getStatusCode(),
                    "The provided token was null or the format was invalid, please try again with legitimate token.", "http://localhost:8081/");
            throw new WebApplicationException(invalidToken.getTitle(),
                    Response.status(invalidToken.getStatus()).entity(invalidToken).build());
        }
    }

    /**
     * this method checks a provided token by examining the expiration time and verifying with the public key.
     *
     * @param extractToken the provided token
     */
    public void verifyToken(final String extractToken) {
        try {
            LOGGER.info("Trying to validate token now");
            String publicKeyLocation = ConfigProvider.getConfig().getConfigValue("mp.jwt.verify.publickey.location").getValue();
            String publicKeyData = KeyUtils.readKeyContent(publicKeyLocation);
            PublicKey publicKey = KeyUtils.decodePublicKey(publicKeyData);
            LOGGER.info("PublicKey successfully extracted.");
            JWTParser jwtParser = new DefaultJWTParser();
            JsonWebToken jsonWebToken = jwtParser.verify(extractToken, publicKey);
            LOGGER.info("Token successfully verified, checking expiration date now");

            // checking if token is expired or expiration time is invalid
            if (jsonWebToken.getExpirationTime() <= 0 || jsonWebToken.getExpirationTime() < Instant.now().getEpochSecond()) {
                // throwing new WebApplicationException because of expired token
                LOGGER.info("Token has expired or invalid expiration time");
                Problem expiredTokenException = generateNewProblem("Expiration issue with token", Response.Status.UNAUTHORIZED.getStatusCode(),
                        "The provided token is either expired or the expiration time is invalid.", "http://localhost:8081/");
                throw new WebApplicationException(expiredTokenException.getTitle(), Response.status(expiredTokenException.getStatus()).entity(expiredTokenException).build());
            }
            LOGGER.info("Token was successfully validated: " + extractToken);
        }
        // catches GeneralSecurityException and IOException if PublicKey content can't be read or decoded
        catch (GeneralSecurityException | IOException e) {
            LOGGER.info("PublicKey could not be read or decoded");
            Problem publicKeyException = generateNewProblem("PublicKey could not be read or decoded", Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                    "There was an issue in reading or decoding the public key.", "http://localhost:8081/");
            throw new WebApplicationException(publicKeyException.getTitle(),
                    Response.status(publicKeyException.getStatus()).entity(publicKeyException).build());
        }
        // catches ParseException if token can't be verified and throws new WebApplicationException
        catch (ParseException e) {
            LOGGER.info("Token could not be verified");
            Problem unverifiableToken = generateNewProblem("Verifying token failed", Response.Status.UNAUTHORIZED.getStatusCode(),
                    "The provided token could not be verified by the PublicKey, please try again with legitimate token.", "http://localhost:8081/");
            throw new WebApplicationException(unverifiableToken.getTitle(),
                    Response.status(unverifiableToken.getStatus()).entity(unverifiableToken).build());
        }
    }

    /**
     * generates a new Problem object used for WebApplicationExceptions.
     *
     * @param title      short summery of the problem type
     * @param statusCode The HTTP status code of the occurring problem
     * @param details    more detailed explanation of the problem
     * @param instance   URI of instance where the problem occurred
     * @return returns a problem object with the provided data
     */
    public Problem generateNewProblem(final String title, final Integer statusCode, final String details, final String instance) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setStatus(statusCode);
        problem.setDetail(details);
        problem.setInstance(instance);
        return problem;
    }

    /**
     * checks the provided LoginInfo.
     *
     * @param loginInfo contains the provided email and password by the user
     * @return true if password matches the user's password from the database
     * false if the password does not match the password in the database or if user is not registered yet
     */
    private boolean checkIfLoginInfoIsValid(final LoginInfo loginInfo) {

        LOGGER.info("Need to check if LoginInfo is valid: " + loginInfo);

        //extracting login information
        String email = loginInfo.getEmail();
        String hashedPassword = HashUtil.getPasswordHash(loginInfo.getPassword());

        // checks if user with provided email address exists
        UserEntity userEntity = dbService.getAllUserEntitiesFromDB().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null);

        //if user with provided email address exists check if password is valid and return result
        if (userEntity != null) {
            LOGGER.info("Checking if user password is valid");

            return userEntity.getPassword().equals(hashedPassword);
        }

        LOGGER.info("No user with provided email address found");

        // if no user with the provided email exists return false
        return false;
    }

}
