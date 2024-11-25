package edu.hm.dako.ecommerce;

import edu.hm.dako.AuthenticationServiceApi;
import edu.hm.dako.model.LoginResultData;
import edu.hm.dako.model.LoginInfo;
import io.quarkus.security.UnauthorizedException;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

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
    DBService dbService;

    /**
     * This method is used for authenticating a user via login with the user's login information.
     * If successful a token is generated and signed.
     * @param loginInfo the user's login information: an email and a password.
     * @param authorizationHeaderValue
     * @return LoginResultData containing the token.
     * @throws UnauthorizedException if the login information is invalid.
     */
    @Override
    public LoginResultData login(LoginInfo loginInfo, String authorizationHeaderValue) {
        if (checkIfLoginInfoIsValid(loginInfo)) {
            LoginResultData loginResultData = new LoginResultData();
            String token =
                    Jwt.issuer("http://localhost:8081/")
                            .upn(loginInfo.getEmail())
                            .sign();

            return loginResultData;
        } else {
            throw new UnauthorizedException("Unauthenticated");
        }
    }

    /**
     * This method is used for registering a new user in the database.
     * @param loginInfo the login information provided by the user, email address and password chosen by the user.
     * @param authorizationHeaderValue
     */
    @Override
    public void register(LoginInfo loginInfo, String authorizationHeaderValue) {
        // hashing user password first
        String hashedPassword = HashUtil.getPasswordHash(loginInfo.getPassword());
        // checks database if userEntity with the provided email already exists
        String email = loginInfo.getEmail();
        UserEntity userEntity = dbService.getAllUserEntitiesFromDB().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null);

        // if email is already in use throws Exception
        if (userEntity != null) {
            //wie werfe ich status code response??
        }
        //if user doesn't exist yet, creates user with provided login information
        dbService.createUserEntity(email, hashedPassword, 1);
        Response.status(Response.Status.CREATED);
    }

    /**
     * This method is used for checking if the token provided is valid or not.
     * @param authorizationHeaderValue
     */
    @Override
    public void validateToken(String authorizationHeaderValue) {

    }

    /**
     * checks the provided LoginInfo
     * @param loginInfo contains the provided email and password by the user
     * @return true if password matches the user's password from the database
     *         false if the password does not match the password in the database or if user is not registered yet
     */
    private boolean checkIfLoginInfoIsValid(final LoginInfo loginInfo) {

        LOGGER.info("Need to check if login data is valid " + loginInfo);

        //extracting login information
        String email = loginInfo.getEmail();
        String hashedPassword = HashUtil.getPasswordHash(loginInfo.getPassword());

        // checks if user with provided email address exists
        UserEntity userEntity = dbService.getAllUserEntitiesFromDB().stream()
                .filter(u -> u.getEmail().equals(email))
                .findFirst()
                .orElse(null);

        //if user with provided email address exists checks if password is valid and returns result
        if (userEntity != null) {

            return userEntity.getPassword().equals(hashedPassword);
        }

        // if no user with the provided email exists returns false
        return false;
    }

}
