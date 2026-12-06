package com.dietplatform.dto;

import com.dietplatform.entity.CustomerOrder;
import com.dietplatform.entity.Meal;
import com.dietplatform.entity.OrderItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** All request/response shapes in one place. Field names match what the React app sends and reads. */
public final class Dtos {

    private Dtos() {}

    // ---------- auth ----------
    public record RegisterRequest(
            @NotBlank(message = "Full name is required") String fullName,
            @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
            String phone,
            @NotBlank(message = "Password is required")
            @Size(min = 6, message = "Password must be at least 6 characters") String password) {}

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {}

    public record UserResponse(Long id, String fullName, String email, String role) {}

    public record LoginResponse(String token, UserResponse user) {}

    // ---------- categories ----------
    public record CategoryRequest(
            @NotBlank(message = "Category name is required") String name,
            String description) {}

    public record CategoryResponse(Long id, String name, String description) {}

    // ---------- meals ----------
    public record MealRequest(
            @NotBlank(message = "Meal name is required") String name,
            String description,
            @NotNull(message = "Select a diet category") Long categoryId,
            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.0", message = "Price can't be negative") BigDecimal price,
            Integer calories,
            BigDecimal proteinG,
            BigDecimal carbsG,
            BigDecimal fatG,
            String imageUrl,
            boolean veg,
            @NotNull(message = "Stock is required")
            @Min(value = 0, message = "Stock can't be negative") Integer availableQty) {}

    public record MealResponse(
            Long id, String name, String description,
            Long categoryId, String categoryName,
            BigDecimal price, Integer calories,
            BigDecimal proteinG, BigDecimal carbsG, BigDecimal fatG,
            String imageUrl, boolean veg, int availableQty, boolean available) {

        public static MealResponse from(Meal m) {
            return new MealResponse(
                    m.getId(), m.getName(), m.getDescription(),
                    m.getCategory().getId(), m.getCategory().getName(),
                    m.getPrice(), m.getCalories(),
                    m.getProteinG(), m.getCarbsG(), m.getFatG(),
                    m.getImageUrl(), m.isVeg(), m.getAvailableQty(),
                    m.isAvailable() && m.getAvailableQty() > 0);
        }
    }

    // ---------- orders ----------
    public record OrderItemRequest(
            @NotNull(message = "Meal is required") Long mealId,
            @NotNull(message = "Quantity is required") @Min(value = 1, message = "Quantity must be at least 1") Integer quantity) {}

    public record PlaceOrderRequest(
            @NotBlank(message = "Delivery address is required") String deliveryAddress,
            @NotNull(message = "Delivery date is required") LocalDate deliveryDate,
            @NotEmpty(message = "Cart is empty") List<@Valid OrderItemRequest> items) {}

    public record StatusRequest(@NotBlank(message = "Status is required") String status) {}

    public record OrderItemResponse(Long mealId, String mealName, int quantity, BigDecimal unitPrice) {
        public static OrderItemResponse from(OrderItem i) {
            return new OrderItemResponse(i.getMeal().getId(), i.getMeal().getName(), i.getQuantity(), i.getUnitPrice());
        }
    }

    public record OrderResponse(
            Long id, String status, BigDecimal totalAmount,
            String deliveryAddress, LocalDate deliveryDate, LocalDateTime createdAt,
            String userName, String userEmail, List<OrderItemResponse> items) {

        public static OrderResponse from(CustomerOrder o) {
            return new OrderResponse(
                    o.getId(), o.getStatus().name(), o.getTotalAmount(),
                    o.getDeliveryAddress(), o.getDeliveryDate(), o.getCreatedAt(),
                    o.getUser().getFullName(), o.getUser().getEmail(),
                    o.getItems().stream().map(OrderItemResponse::from).toList());
        }
    }
}
