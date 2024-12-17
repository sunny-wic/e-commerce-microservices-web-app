# AuthenticationService

The **AuthenticationService** is an essential backend service and is responsible for managing users in the system. It provides the functionality of registering new users, creating **JsonWebTokens** if logged in and checking them for validity.

## Features

- **Register new users**: Register a new user if not already registered in the database.
- **Login users**: Login users providing there credentials and creating token if provided credentials were valid.
- **Validate tokens**: Checks if provided token is valid and returns a response based on that.

## Endpoints

1. **Register users** 
    
    - **HTTP-Method**: POST
    - **Path**: /users
    - **OperationID**: register

    - **Description**:
      - Registers new user in the database if not already registered.

    - **Responses**:

        - 204 NO CONTENT: user was successfully registered.
        - 400 BAD REQUEST: user could not be registered because provided email was faulty or user already exists.


2. **Login users**

   - **HTTP-Method**: POST
   - **Path**: /tokens
   - **OperationID**: login

   - **Description**:
     - checks login information provided by user and creates new JWT token if correct. 

   - **Responses**:

     - 200 OK: returns the created token and userdata.
     - 401 UNAUTHORIZED: user could not be logged in due to false login information.


3. **Validate tokens**

    - **HTTP-Method**: GET
    - **Path**: /tokens
    - **OperationID**: validateToken

    - **Description**:
        - checks and validates provided tokens, usually called by other services.

    - **Responses**:

        - 204 NO CONTENT: token was successfully validated.
        - 401 UNAUTHORIZED: provided token could not be verified or is expired.

## **Security**
- **JWT Tokens**:
  - **JsonWebTokens** are used for providing security throughout the whole system. 
  - Every token is checked and validated by the AuthenticationService first before usage. 
    - It is checked if the token is still unexpired and if it was signed by the AuthenticationService, as it is the only service capable of doing that.
  - The tokens contain the user ID and role used by the other services internally.

## **Database**

The database entity used for the AuthenticationService is called an UserEntity and represents a registered user. 
- Every entity has the following attributes:
  - **email**: the email address is provided at the registration and used as the ID for the user throughout the system as well as the username at login. There can not be more than one UserEntity with the same email.
  - **password**: the password is also provided at the registration and is used for the login process as well. It is always stored as a hashed value.
  - **role**: the role is being assigned at registration. They are as follows:
    - **0, the admin role**: admin accounts are manually assigned in the database and always startup with the system. They are used to grant access to certain features a normal user should not have access to.
    - **1, the user role**: this role signalizes that the current interaction with the system is by an ordinary user. This role is always assigned when registering by normal means, through the register method.
    - **2, the service role**: specifically used for the internal services to only grand them access to certain functionalities, initialized same as admin accounts at startup.