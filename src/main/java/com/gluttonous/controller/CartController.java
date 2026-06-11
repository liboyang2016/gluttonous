package com.gluttonous.controller;

import com.gluttonous.dto.AddCartItemRequest;
import com.gluttonous.dto.CartResponse;
import com.gluttonous.model.User;
import com.gluttonous.service.AuthService;
import com.gluttonous.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final AuthService authService;
    private final CartService cartService;

    public CartController(AuthService authService, CartService cartService) {
        this.authService = authService;
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "eventId", required = false) Long eventId
    ) {
        User user = authService.requireUser(authorization);
        return cartService.getCart(user, eventId);
    }

    @PostMapping("/items")
    public CartResponse addItem(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        User user = authService.requireUser(authorization);
        return cartService.addItem(user, request);
    }

    @DeleteMapping("/items/{foodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "eventId", required = false) Long eventId,
            @PathVariable Long foodId
    ) {
        User user = authService.requireUser(authorization);
        cartService.removeItem(user, eventId, foodId);
    }
}
