package edu.hm.dako.ecommerce;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Order;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AggregationServiceQuarkusTest {
    private static final String DEFAULT_USER = "aagg-test-user@hm.edu";
    private static final String DEFAULT_USER_PW = "verY$ecUr3password?";
    private static final String ADMIN_USER = "admin@dako.com";  // TODO: Change here
    private static final String ADMIN_USER_PW = "admin";  // TODO: Change here

    @Test
    @Order(1)
    public void testRegisterUser() {
        UserCredentials testCredentials = createTestCredentials(DEFAULT_USER, DEFAULT_USER_PW);

        given()
                .contentType("application/json")
                .body(testCredentials)
                .when().post("/register")
                .then()
                .statusCode(204);
    }

    @Test
    @Order(2)
    public void testRegisterExistingUser() {
        UserCredentials testCredentials = createTestCredentials(DEFAULT_USER, DEFAULT_USER_PW);


        given()
                .contentType("application/json")
                .body(testCredentials)
                .when().post("/register")
                .then()
                .statusCode(greaterThanOrEqualTo(400));
    }

    @Test
    @Order(3)
    public void testLoginUser() {
        given()
                .contentType("application/json")
                .body(createTestCredentials(DEFAULT_USER, DEFAULT_USER_PW))
                .when().post("/login")
                .then()
                .statusCode(200)
                .body("email", is(DEFAULT_USER))
                .body("access_level", is(1));
    }

    @Test
    @Order(4)
    public void testLoginAdminUser() {
        given()
                .contentType("application/json")
                .body(createTestCredentials(ADMIN_USER, ADMIN_USER_PW))
                .when().post("/login")
                .then()
                .statusCode(200)
                .body("email", is(ADMIN_USER))
                .body("access_level", is(0));
    }

    @Test
    @Order(5)
    public void testAddProductAsNormalUser() {
        Product testProduct = TestDataUtil.generateTestProduct();

        given()
                .header("Authorization", loginAndGetAccessToken(false))
                .contentType("application/json")
                .body(testProduct)
                .when().post("/products")
                .then()
                .statusCode(greaterThanOrEqualTo(400));
    }

    @Test
    @Order(6)
    public void testAddProductAsAdminUser() {
        Product testProduct = TestDataUtil.generateTestProduct();

        given()
                .header("Authorization", loginAndGetAccessToken(true))
                .contentType("application/json")
                .body(testProduct)
                .when().post("/products")
                .then()
                .statusCode(200)
                .body("name", is(testProduct.getName()))
                .body("description", is(testProduct.getDescription()))
                .body("price", is((float) testProduct.getPrice()))
                .body("stock", is(testProduct.getStock()));
    }

    @Test
    @Order(7)
    public void testGetProducts() {
        given()
                .when().get("/products")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    @Order(8)
    public void testCheckout() {
        List<Product> productsBeforeCheckout = getProductList();
        Cart testCart = createCartFromProducts();

        given()
                .header("Authorization", loginAndGetAccessToken())
                .contentType("application/json")
                .body(testCart)
                .when().post("/checkout")
                .then()
                .statusCode(204);

        List<Product> productsAfterCheckout = getProductList();
        Assertions.assertEquals(productsBeforeCheckout.size(), productsAfterCheckout.size());

        for (int i = 0; i < productsBeforeCheckout.size(); i++) {
            if (productsBeforeCheckout.get(i).getStock() > 0) {
                Assertions.assertEquals(productsBeforeCheckout.get(i).getStock() - 1, productsAfterCheckout.get(i).getStock());
            }
        }
    }

    @Test
    @Order(9)
    public void testGetOrders() throws InterruptedException {
        // Wait for 2 seconds to ensure the checkout process is complete
        Thread.sleep(2000);

        given()
                .header("Authorization", loginAndGetAccessToken())
                .when().get("/orders")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    @Order(10)
    public void testCancelOrder() {
        List<edu.hm.dako.ecommerce.Order> testOrders = getOrderList();

        if (testOrders.isEmpty()) {
            Assertions.fail();
        }
        edu.hm.dako.ecommerce.Order testOrder = testOrders.getFirst();

        given()
                .header("Authorization", loginAndGetAccessToken())
                .contentType("application/json")
                .body(testOrder)
                .when().delete("/orders")
                .then()
                .statusCode(204);

        List<edu.hm.dako.ecommerce.Order> testOrdersAfterDeletion = getOrderList();
        Assertions.assertEquals(testOrders.size() - 1, testOrdersAfterDeletion.size());
    }

    @Test
    @Order(11)
    public void testGetOrdersContent() throws InterruptedException {
        Cart testCart = createCartFromProducts();
        given()
                .header("Authorization", loginAndGetAccessToken())
                .contentType("application/json")
                .body(testCart)
                .when().post("/checkout")
                .then()
                .statusCode(204);

        // Wait for 2 seconds to ensure the checkout process is complete
        Thread.sleep(2000);

        List<edu.hm.dako.ecommerce.Order> testOrders = getOrderList();
        Assertions.assertEquals(1, testOrders.size());

        edu.hm.dako.ecommerce.Order testOrder = testOrders.getFirst();
        Assertions.assertEquals(testOrder.getItems().size(), testCart.getCartItems().size());

        for (int i = 0; i < testOrder.getItems().size(); i++) {
            OrderItem orderItem = testOrder.getItems().get(i);
            Product cartProduct = testCart.getCartItems().get(i).getProduct();
            Assertions.assertEquals(orderItem.getProductId(), cartProduct.getId());
            Assertions.assertEquals(orderItem.getName(), cartProduct.getName());
        }
    }



    private static UserCredentials createTestCredentials(String email, String password) {
        UserCredentials testCredentials = new UserCredentials();
        testCredentials.setEmail(email);
        testCredentials.setPassword(password);
        return testCredentials;
    }

    private static String loginAndGetAccessToken() {
        return loginAndGetAccessToken(false);
    }

    private static String loginAndGetAccessToken(boolean useAdmin) {
        UserCredentials testCredentials;
        if (useAdmin) {
            testCredentials = createTestCredentials(ADMIN_USER, ADMIN_USER_PW);
        } else {
            testCredentials = createTestCredentials(DEFAULT_USER, DEFAULT_USER_PW);
        }

        return "Bearer " + given()
                .contentType("application/json")
                .body(testCredentials)
                .when().post("/login")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getString("access_token");
    }

    private Cart createCartFromProducts() {
        List<Product> products = getProductList();

        List<CartItem> cartItems = new ArrayList<>();

        for (Product product : products) {
            if (product.getStock() > 0) {
                CartItem cartItem = new CartItem();
                cartItem.setId(product.getId());
                cartItem.setAmount(1);
                cartItem.setProduct(product);
                cartItems.add(cartItem);
            }
        }

        Cart cart = new Cart();
        cart.setCartItems(cartItems);

        return cart;
    }

    private static List<Product> getProductList() {
        return given()
                .when().get("/products")
                .then()
                .statusCode(200)
                .extract().jsonPath().getList(".", Product.class);
    }

    private static List<edu.hm.dako.ecommerce.Order> getOrderList() {
        return given()
                .header("Authorization", loginAndGetAccessToken())
                .when().get("/orders")
                .then()
                .statusCode(200)
                .extract().jsonPath().getList(".", edu.hm.dako.ecommerce.Order.class);
    }
}