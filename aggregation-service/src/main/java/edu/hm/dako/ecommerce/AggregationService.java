package edu.hm.dako.ecommerce;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.hm.dako.ApiClient;
import edu.hm.dako.ApiException;
import edu.hm.dako.authentication.AuthenticationServiceApi;
import edu.hm.dako.authentication.model.LoginInfo;
import edu.hm.dako.authentication.model.LoginResultData;
import edu.hm.dako.product.ProductServiceApi;
import edu.hm.dako.product.model.ProductList;
import edu.hm.dako.checkout.CheckoutServiceApi;
import edu.hm.dako.checkout.model.Cart;
import edu.hm.dako.checkout.model.CartItem;
import edu.hm.dako.order.OrderServiceApi;
import edu.hm.dako.order.model.OrdersResponse;
import edu.hm.dako.order.model.Order;
import edu.hm.dako.order.model.OrderItem;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * This service is the only service used by the frontend and needs to forward requests to the other service
 * of the online shop.
 */
@Path("/")
public class AggregationService {

    private static final Logger LOGGER = Logger.getLogger(AggregationService.class.getName());

    @Inject
    private ObjectMapper objectMapper;

    /**
     * Returns the orders of the user identified by the JWT token.
     *
     * @param authorizationHeaderValue - the JWT token
     * @return - the orders of the users.
     */
    @GET
    @Path("orders")
    @Produces("application/json")
    public List<Order> getOrders(@HeaderParam("Authorization") final String authorizationHeaderValue) throws ApiException {
        LOGGER.info("Received getOrders Call with Authorization header " + authorizationHeaderValue);

        // Validate token
        validateToken(authorizationHeaderValue);

        // Create API Client
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8084"); // OrderService Base URL
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);

        // Create OrderServiceApi
        OrderServiceApi orderServiceApi = new OrderServiceApi(apiClient);

        // Get orders from OrderService
        OrdersResponse ordersResponse = orderServiceApi.getOrders();
        LOGGER.info("OrdersResponse successfully fetched from OrderService");

        // Check if ordersResponse or its orders list is null
        if (ordersResponse == null || ordersResponse.getOrders() == null) {
            LOGGER.warning("OrdersResponse or Orders list is null");
            throw new WebApplicationException("OrderResponse is null.", Response.Status.BAD_REQUEST);
        }

        // Create List for orders
        List<Order> orders = new ArrayList<>();

        // Iterate over all orders
        for (Order serviceOrder : ordersResponse.getOrders()) {
            Order order = new Order();
            order.setId(serviceOrder.getId());
            order.setUserId(serviceOrder.getUserId());

            // Initialize items list and check for null
            List<OrderItem> orderItems = new ArrayList<>();
            if (serviceOrder.getItems() != null) {
                for (OrderItem serviceItem : serviceOrder.getItems()) {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProductName(serviceItem.getProductName());
                    orderItem.setProductId(serviceItem.getProductId());
                    orderItem.setQuantity(serviceItem.getQuantity());
                    orderItem.setProductPrice(serviceItem.getProductPrice());
                    orderItem.setShortDescription(serviceItem.getShortDescription());

                    orderItems.add(orderItem);
                }
            }

            // Set Order-Information
            order.setItems(orderItems);

            // Add order to list
            orders.add(order);
        }

        return orders;
    }


    /**
     * Cancels the order provided as a request parameter for the user identified by the JWT token.
     *
     * @param orderData                - the order that should be cancelled.
     * @param authorizationHeaderValue - the JWT token
     */
    @DELETE
    @Path("orders")
    public void cancelOrder(final Order orderData, @HeaderParam("Authorization") final String authorizationHeaderValue) {
        // cancelling orders is only possible for logged-in users
        validateToken(authorizationHeaderValue);
        try {
            LOGGER.info("received data to cancel an order with Authorization header " + authorizationHeaderValue + ", needs to be forwarded to order service: " + objectMapper.writeValueAsString(orderData));
        } catch (JsonProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not unmarshall order Data " + orderData);
        }

        // create API Client
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8084"); // OrderService Base URL
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);

        // create OrderServiceApi
        OrderServiceApi orderServiceApi = new OrderServiceApi(apiClient);

        //cancelling order
        try {
            orderServiceApi.cancelOrder(orderData.getId());
        } catch (ApiException e) {
            LOGGER.severe("Order could not be cancelled");
            throw new OrderCancellationException("Order could not be cancelled", e);
        }
    }

    /**
     * Returns the products offered by the online shop.
     *
     * @return - a list of products.
     */
    @GET
    @Path("products")
    public List<Product> getProducts() {
        LOGGER.info("Fetching products from Product Service");
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8082");
        ProductServiceApi productServiceApi = new ProductServiceApi(apiClient);

        try {
            ProductList productList = productServiceApi.getProducts();
            if (productList == null || productList.getProducts() == null) {
                throw new WebApplicationException("No products found", Response.Status.NOT_FOUND);
            }

            LOGGER.info("Fetched " + productList.getProducts().size() + " products.");
            return productList.getProducts().stream()
                    .map(this::mapToProduct)
                    .toList();

        } catch (ApiException e) {
            LOGGER.log(Level.SEVERE, "Error while fetching products: " + e.getMessage(), e);
            throw new WebApplicationException("Error fetching products from Product Service", Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    // viewing products is possible for the public
//        List<Product> products = new ArrayList<>();
//
//        products.add(TestDataUtil.generateTestProduct());
//        products.add(TestDataUtil.generateTestProduct());
//        products.add(TestDataUtil.generateTestProduct());
//        Product productWithoutStock = TestDataUtil.generateTestProduct();
//        productWithoutStock.setStock(0);
//        products.add(productWithoutStock);
//        products.add(TestDataUtil.generateTestProduct());
//        products.add(TestDataUtil.generateTestProduct());
//
//        return products;

    /**
     * Adds a new product to the online shop.
     *
     * @param productData              - the product that should be added.
     * @param authorizationHeaderValue - the JWT token of the user.
     * @return - the product that has been added.
     */
    @POST
    @Path("products")
    public Product addProduct(final Product productData, @HeaderParam("Authorization") final String authorizationHeaderValue) {
        LOGGER.info("Validate admin rights for adding products");
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8082");
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);

        validateToken(authorizationHeaderValue);
        try {
            ProductServiceApi productServiceApi = new ProductServiceApi(apiClient);
            LOGGER.info("received data about a new product with Authorization header " + authorizationHeaderValue + ", needs to be forwarded to product service: " + objectMapper.writeValueAsString(productData));
            edu.hm.dako.product.model.Product newProduct = new edu.hm.dako.product.model.Product();
            newProduct.setName(productData.getName());
            newProduct.setDescription(productData.getDescription());
            newProduct.setShortDescription(productData.getShortDesc());
            newProduct.setPrice(productData.getPrice());
            newProduct.setStock(productData.getStock());
            newProduct.setId(productServiceApi.addProduct(newProduct).getId());

            return mapToProduct(newProduct);

        } catch (JsonProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not unmarshall product Data " + productData);
            throw new WebApplicationException("Error processing product data", Response.Status.BAD_REQUEST);
        } catch (ApiException e) {
            LOGGER.log(Level.SEVERE, "Error adding product: " + e.getMessage(), e);
            throw new WebApplicationException("Error adding product", Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Maps a backend product model to a frontend product DTO.
     *
     * @param product the product from the backend service to be mapped
     * @return the object containing the mapped product data
     */
    private Product mapToProduct(final edu.hm.dako.product.model.Product product) {
        Product productDisplayDto = new Product();
        productDisplayDto.setId(String.valueOf(product.getId()));
        productDisplayDto.setName(product.getName());
        productDisplayDto.setStock(product.getStock());
        productDisplayDto.setPrice(product.getPrice());
        productDisplayDto.setShortDesc(product.getShortDescription());
        productDisplayDto.setDescription(product.getDescription());
        return productDisplayDto;
    }

    /**
     * Checkout the shopping cart for the user identified by the JWT token.
     *
     * @param cart                     - the shopping cart with the list of products.
     * @param authorizationHeaderValue - the JWT token of the user.
     */
    @POST
    @Path("checkout")
    public void checkout(final Cart cart, @HeaderParam("Authorization") final String authorizationHeaderValue) {
        // adding products is only possible for logged-in users
        validateToken(authorizationHeaderValue);
        try {
            LOGGER.info("received checkout data with Authorization header " + authorizationHeaderValue + ", needs to be forwarded to checkout service: " + objectMapper.writeValueAsString(cart));
        } catch (JsonProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not unmarshall cart Data " + cart);
        }

        CheckoutServiceApi checkoutServiceApi = new CheckoutServiceApi(new ApiClient());
        try {
            checkoutServiceApi.checkoutCarts(convertCart(cart));
        } catch (ApiException e) {
            LOGGER.log(Level.SEVERE, "Could not unmarshall cart Data " + cart);
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build());
        }
    }

    private Cart convertCart(final Cart cart) {
        Cart convertedCart = new Cart();
        List<CartItem> convertedCartItems = new ArrayList<>();

        for (CartItem cartItem : cart.getCartItems()) {
            convertedCartItems.add(convertCartItem(cartItem));
        }

        convertedCart.setCartItems(convertedCartItems);
        return convertedCart;
    }

    private CartItem convertCartItem(final CartItem cartItem) {
        CartItem convertedItem = new CartItem();
        convertedItem.setId(cartItem.getId());
        convertedItem.setAmount(cartItem.getAmount());
        convertedItem.setProductId(cartItem.getProductId());
        return convertedItem;
    }

    /**
     * Method for the frontend to register new users.
     *
     * @param userCredentials - the user credentials.
     */
    @POST
    @Path("register")
    @Consumes("application/json")
    public void registerUser(final UserCredentials userCredentials) {
        try {
            LOGGER.info("received registration data needs to be forwarded to authentication service: " + objectMapper.writeValueAsString(userCredentials));
            // new ApiClient
            ApiClient apiClient = new ApiClient();
            // Setting base path for apiClient
            apiClient.setBasePath("http://localhost:8081");
            // new AuthenticationServiceApi with apiClient
            AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);
            // Authentication Service register method call
            authenticationServiceApi.register(mapUserCredentialsToLoginInfo(userCredentials));
        } catch (JsonProcessingException e) {
            LOGGER.log(Level.SEVERE, "Could not unmarshall registration Data " + userCredentials);
        }
        // catching ApiException
        catch (ApiException e) {
            // checking if Exception matches status code 400
            if (e.getCode() == Response.Status.BAD_REQUEST.getStatusCode()) {
                throw new WebApplicationException("Provided email address incorrect or already in use.", Response.Status.BAD_REQUEST);
            }
            // else throws Internal Server Error
            else {
                throw new WebApplicationException("Internal Server Error", Response.Status.INTERNAL_SERVER_ERROR);
            }
        }
    }

    /**
     * Login method for the frontend.
     *
     * @param userCredentials - the user credentials.
     * @return - a UserData object including a JWT token and other data about the user
     * @throws ApiException - in case the authentication service could not be reached.
     */
    @POST
    @Path("login")
    @Consumes("application/json")
    @Produces("application/json")
    public UserData loginUser(final UserCredentials userCredentials) throws ApiException {
        ApiClient apiClient = new ApiClient();
        apiClient.setBasePath("http://localhost:8081");

        // apiClient.addDefaultHeader("Authorization", "Bearer ...."); for other services you can forward the
        // Authorization header using apiClient.addDefaultHeader without the need to define it in the yaml for each
        // operation

        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);

        // Translate Frontend Data Model to Backend Data Model
        LoginInfo loginInfo = mapUserCredentialsToLoginInfo(userCredentials);
        LoginResultData loginResultData = authenticationServiceApi.login(loginInfo);

        // Translate backend Data Model to Frontend Data Model
        return mapLoginResultDataToUserData(loginResultData);
    }

    /**
     * This method translates the data UserCredentials model used by the Aggregation Service to the
     * LoginInfo data model used by the Authentication Service.
     *
     * @param userCredentials - user credentials received by the frontend.
     * @return the LoginInfo model containing the user credentials.
     */
    private LoginInfo mapUserCredentialsToLoginInfo(final UserCredentials userCredentials) {
        LoginInfo loginInfo = new LoginInfo();
        loginInfo.setEmail(userCredentials.getEmail());
        loginInfo.setPassword(userCredentials.getPassword());
        return loginInfo;
    }

    /**
     * This method translates the data LoginResultData model used by the Authentication Service to the
     * UserData data model used by the Aggregation Service.
     *
     * @param loginResultData - login result data received from the authentication service.
     * @return the UserData model containing the login result data.
     */
    private UserData mapLoginResultDataToUserData(final LoginResultData loginResultData) {
        UserData userData = new UserData();
        userData.setId(loginResultData.getUser().getId());
        userData.setEmail(loginResultData.getUser().getEmail());
        userData.setAccessLevel(loginResultData.getUser().getAccessLevel());
        userData.setAccessToken(loginResultData.getAccessToken());
        return userData;
    }

    /**
     * Validates the token.
     *
     * @param authorizationHeaderValue - the JWT token that needs to be validated.
     */
    private void validateToken(final String authorizationHeaderValue) {
        LOGGER.info("Forwarding the authorizationHeader to Authentication Service for Validation");
        // new ApiClient
        ApiClient apiClient = new ApiClient();
        // Setting base path for apiClient
        apiClient.setBasePath("http://localhost:8081");
        //adding default Header
        apiClient.addDefaultHeader("Authorization", authorizationHeaderValue);
        // new AuthenticationServiceApi with apiClient
        AuthenticationServiceApi authenticationServiceApi = new AuthenticationServiceApi(apiClient);

        try {
            // Authentication Service validateToken method call
            authenticationServiceApi.validateToken();
        }
        // catching ApiException
        catch (ApiException e) {
            // checking if Exception matches status code 401
            if (e.getCode() == Response.Status.UNAUTHORIZED.getStatusCode()) {
                throw new WebApplicationException("Token is invalid or expired", Response.Status.UNAUTHORIZED);
            }
            // else throws Internal Server Error
            else {
                throw new WebApplicationException("Internal Server Error", Response.Status.INTERNAL_SERVER_ERROR);
            }
        }

    }
}
