package edu.hm.dako.ecommerce.Services;

import edu.hm.dako.ecommerce.Entity.CartEntity;
import edu.hm.dako.ecommerce.Entity.CartItemEntity;
import edu.hm.dako.model.Cart;
import edu.hm.dako.model.CartItem;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.stream.Collectors;

import static io.quarkus.arc.impl.UncaughtExceptions.LOGGER;

/**
 * Die Klasse {@code Converter} bietet Funktionen zur Konvertierung zwischen
 * Domänenobjekten (z. B. {@code Cart} und {@code CartItem}) und ihren entsprechenden
 * Entitäten (z. B. {@code CartEntity} und {@code CartItemEntity}).
 *
 * <p>Diese Klasse ist mit {@code @ApplicationScoped} annotiert, um ihre Verwendung
 * in einem CDI-konformen Framework zu ermöglichen. Sie wird verwendet, um Daten
 * aus der Aggregationsebene in eine persistenzfreundliche Struktur und umgekehrt
 * zu transformieren.</p>
 */
@ApplicationScoped
public class Converter {

    /**
     * Konvertiert ein `Cart`-Objekt zu einer `CartEntity`.
     *
     * @param cart Das `Cart`-Objekt vom AggregationService.
     * @param userId Die ID des Benutzers.
     * @return Die konvertierte `CartEntity`.
     */
    public CartEntity mapToCartEntity(final Cart cart, final String userId) {
        CartEntity cartEntity = new CartEntity();
        cartEntity.setUserid(userId);
        cartEntity.setUserEmail(userId);
        // Konvertiere die CartItems
        List<CartItemEntity> cartItemEntities = cart.getCartItems().stream()
                .map(this::mapToCartItemEntity)
                .collect(Collectors.toList());
        cartEntity.setCartItems(cartItemEntities);
        return cartEntity;
    }

    /**
     * Konvertiert ein `CartItem`-Objekt zu einer `CartItemEntity`.
     *
     * @param cartItem Das `CartItem`-Objekt.
     * @return Die konvertierte `CartItemEntity`.
     */
    public CartItemEntity mapToCartItemEntity(final CartItem cartItem) {
        if (cartItem.getProductId() == null) {
            throw new IllegalArgumentException("Product id must not be null");
        }
        CartItemEntity cartItemEntity = new CartItemEntity();
        cartItemEntity.setName(cartItem.getName());
        cartItemEntity.setProductId(cartItem.getProductId());
        cartItemEntity.setAmount(cartItem.getAmount());
        cartItemEntity.setPrice(cartItem.getPrice());
        cartItemEntity.setProductType(cartItem.getProductType());
        cartItemEntity.setShortDescription(cartItem.getShortDescription());
        return cartItemEntity;
    }

    /**
     * Konvertiert eine `CartEntity` zu einem `Cart`-Objekt.
     *
     * @param cartEntity Die `CartEntity`.
     * @return Das konvertierte `Cart`-Objekt.
     */
    public Cart mapToCartModel(final CartEntity cartEntity) {
        if (cartEntity == null) {
            LOGGER.info("Cart entity is null");
            throw new IllegalArgumentException("Cart entity is null");
        }
        Cart cart = new Cart();
        cart.setCartId(String.valueOf(cartEntity.getId()));
        cart.setUserId(String.valueOf(cartEntity.getUserid()));
        cart.setUserEmail(cartEntity.getUserid());
        cart.setCartItems(cartEntity.getCartItems().stream()
                .map(this::mapToCartItemModel)
                .collect(Collectors.toList()));
        return cart;
    }

    /**
     * Konvertiert eine `CartItemEntity` zu einem `CartItem`-Objekt.
     *
     * @param cartItemEntity Die `CartItemEntity`.
     * @return Das konvertierte `CartItem`-Objekt.
     */
    public CartItem mapToCartItemModel(final CartItemEntity cartItemEntity) {
        CartItem cartItem = new CartItem();
        cartItem.setId(cartItemEntity.getId());
        cartItem.setAmount(cartItemEntity.getAmount());
        cartItem.setName(cartItemEntity.getName());
        cartItem.setProductId(cartItemEntity.getProductId());
        cartItem.setPrice(cartItemEntity.getPrice());
        cartItem.setProductType(cartItemEntity.getProductType());
        cartItem.setShortDescription(cartItemEntity.getShortDescription());
        return cartItem;
    }
}

