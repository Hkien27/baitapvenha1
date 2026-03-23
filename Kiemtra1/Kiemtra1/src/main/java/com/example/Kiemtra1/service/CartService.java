package com.example.Kiemtra1.service;

import com.example.Kiemtra1.dto.CartItem;
import com.example.Kiemtra1.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    public static final String CART_SESSION_KEY = "cart";

    public List<CartItem> getCart(HttpSession session) {
        Object cart = session.getAttribute(CART_SESSION_KEY);
        if (cart instanceof List<?>) {
            @SuppressWarnings("unchecked")
            List<CartItem> items = (List<CartItem>) cart;
            return items;
        }
        List<CartItem> newCart = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, newCart);
        return newCart;
    }

    public void addToCart(HttpSession session, Product product, String image, int quantity) {
        int safeQuantity = Math.max(quantity, 1);
        List<CartItem> cart = getCart(session);
        CartItem existingItem = cart.stream()
                .filter(item -> item.getProductId().equals(product.getId()))
                .findFirst()
                .orElse(null);

        if (existingItem == null) {
            cart.add(new CartItem(product.getId(), product.getName(), product.getPrice(), image, safeQuantity));
        } else {
            existingItem.setQuantity(existingItem.getQuantity() + safeQuantity);
            existingItem.setImage(image);
        }

        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public int getCartCount(HttpSession session) {
        return getCart(session).stream().mapToInt(CartItem::getQuantity).sum();
    }

    public BigDecimal getCartTotal(HttpSession session) {
        return getCart(session).stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void removeFromCart(HttpSession session, Long productId) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getProductId().equals(productId));
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void clearCart(HttpSession session) {
        session.setAttribute(CART_SESSION_KEY, new ArrayList<CartItem>());
    }
}
