
package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.*;
import org.yearup.repository.OrderRepository;
import org.yearup.repository.OrderLineItemRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;

    public OrderService(
            OrderRepository orderRepository,
            OrderLineItemRepository orderLineItemRepository,
            ShoppingCartService shoppingCartService,
            ProfileService profileService) {

        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
    }

    @Transactional
    public Order checkout(int userId) {

        // Retrieve the customer's shopping cart
        ShoppingCart cart = shoppingCartService.getByUserId(userId);

        if (cart.getItems().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Shopping cart is empty");
        }

        // Retrieve the customer's shipping profile
        Profile profile = profileService.getByUserId(userId);

        if (profile == null ||
                profile.getAddress() == null || profile.getAddress().isBlank() ||
                profile.getCity() == null || profile.getCity().isBlank() ||
                profile.getState() == null || profile.getState().isBlank() ||
                profile.getZip() == null || profile.getZip().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please complete your shipping profile before checkout");
        }

        // Create the order
        Order order = new Order();

        order.setUserId(userId);
        order.setDate(LocalDateTime.now());
        order.setAddress(profile.getAddress());
        order.setCity(profile.getCity());
        order.setState(profile.getState());
        order.setZip(profile.getZip());
        order.setShippingAmount(BigDecimal.ZERO);

        // Save the order first to generate its ID
        Order savedOrder = orderRepository.save(order);

        // Create an order line item for every cart product
        List<OrderLineItem> lineItems = new ArrayList<>();

        for (ShoppingCartItem cartItem : cart.getItems().values()) {

            OrderLineItem lineItem = new OrderLineItem();

            lineItem.setOrderId(savedOrder.getOrderId());
            lineItem.setProductId(cartItem.getProductId());
            lineItem.setSalesPrice(cartItem.getProduct().getPrice());
            lineItem.setQuantity(cartItem.getQuantity());
            lineItem.setDiscount(cartItem.getDiscountPercent());

            lineItems.add(lineItem);
        }

        // Save all purchased products
        orderLineItemRepository.saveAll(lineItems);

        // Clear the cart after successful order creation
        shoppingCartService.clearCart(userId);

        return savedOrder;
    }
}
