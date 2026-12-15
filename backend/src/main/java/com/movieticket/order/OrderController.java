package com.movieticket.order;

import com.movieticket.common.ApiResponse;
import com.movieticket.common.PageResponse;
import com.movieticket.order.dto.CreateOrderRequest;
import com.movieticket.order.dto.OrderResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping({"", "/my"})
    public ApiResponse<PageResponse<OrderResponse>> myOrders(
            Authentication authentication,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) OrderStatus status
    ) {
        return ApiResponse.ok(orderService.listMyOrders(
                authentication.getName(),
                status,
                page,
                pageSize
        ));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderResponse> detail(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ApiResponse.ok(orderService.getMyOrder(authentication.getName(), id));
    }

    @PostMapping
    public ApiResponse<OrderResponse> create(
            Authentication authentication,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return ApiResponse.ok(
                "下单成功",
                orderService.createOrder(authentication.getName(), request)
        );
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<OrderResponse> pay(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("支付成功", orderService.payOrder(authentication.getName(), id));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderResponse> cancel(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("订单已取消", orderService.cancelOrder(authentication.getName(), id));
    }

    @PostMapping("/{id}/refund")
    public ApiResponse<OrderResponse> refund(
            Authentication authentication,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("退款成功", orderService.refundOrder(authentication.getName(), id));
    }
}
