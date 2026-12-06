package com.dietplatform.service;

import com.dietplatform.dto.Dtos.*;
import com.dietplatform.entity.*;
import com.dietplatform.exception.ApiException;
import com.dietplatform.repository.MealRepository;
import com.dietplatform.repository.OrderRepository;
import com.dietplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepo;
    private final MealRepository mealRepo;
    private final UserRepository userRepo;

    /** Book an order: check stock, reduce stock and save, all in one transaction. */
    @Transactional
    public OrderResponse place(String email, PlaceOrderRequest req) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> ApiException.notFound("User not found"));

        if (req.deliveryDate().isBefore(LocalDate.now())) {
            throw ApiException.badRequest("Delivery date can't be in the past");
        }

        CustomerOrder order = new CustomerOrder();
        order.setUser(user);
        order.setDeliveryAddress(req.deliveryAddress().trim());
        order.setDeliveryDate(req.deliveryDate());

        BigDecimal total = BigDecimal.ZERO;

        // lock meals in a fixed order (by id) to avoid deadlocks between two orders
        List<OrderItemRequest> sorted = req.items().stream()
                .sorted(Comparator.comparing(OrderItemRequest::mealId))
                .toList();

        for (OrderItemRequest item : sorted) {
            Meal meal = mealRepo.findByIdForUpdate(item.mealId())
                    .orElseThrow(() -> ApiException.notFound("Meal not found"));

            if (meal.isDeleted()) {
                throw ApiException.badRequest(meal.getName() + " is no longer available");
            }
            if (meal.getAvailableQty() < item.quantity()) {
                throw ApiException.badRequest(
                        "Only " + meal.getAvailableQty() + " left of " + meal.getName());
            }

            meal.setStock(meal.getAvailableQty() - item.quantity());

            OrderItem oi = new OrderItem();
            oi.setMeal(meal);
            oi.setQuantity(item.quantity());
            oi.setUnitPrice(meal.getPrice());          // price is taken from the DB, never from React
            order.addItem(oi);

            total = total.add(meal.getPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }

        order.setTotalAmount(total);
        return OrderResponse.from(orderRepo.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> mine(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> ApiException.notFound("User not found"));
        return orderRepo.findByUserOrderByIdDesc(user).stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse cancel(String email, Long orderId) {
        CustomerOrder o = orderRepo.findById(orderId)
                .filter(x -> x.getUser().getEmail().equals(email))     // users can only cancel their own
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        if (o.getStatus() != OrderStatus.PLACED) {
            throw ApiException.badRequest("Only orders in PLACED status can be cancelled");
        }
        restoreStock(o);
        o.setStatus(OrderStatus.CANCELLED);
        return OrderResponse.from(o);
    }

    // ---------- admin ----------
    @Transactional(readOnly = true)
    public List<OrderResponse> all() {
        return orderRepo.findAllByOrderByIdDesc().stream().map(OrderResponse::from).toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, String statusText) {
        OrderStatus next;
        try {
            next = OrderStatus.valueOf(statusText.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest("Unknown status: " + statusText);
        }
        CustomerOrder o = orderRepo.findById(orderId)
                .orElseThrow(() -> ApiException.notFound("Order not found"));

        if (o.getStatus() == OrderStatus.CANCELLED || o.getStatus() == OrderStatus.DELIVERED) {
            throw ApiException.badRequest("This order is already " + o.getStatus() + " and can't be changed");
        }
        if (next == OrderStatus.CANCELLED) {
            restoreStock(o);
        }
        o.setStatus(next);
        return OrderResponse.from(o);
    }

    private void restoreStock(CustomerOrder o) {
        for (OrderItem item : o.getItems()) {
            Meal meal = mealRepo.findByIdForUpdate(item.getMeal().getId())
                    .orElseThrow(() -> ApiException.notFound("Meal not found"));
            meal.setStock(meal.getAvailableQty() + item.getQuantity());
        }
    }
}
