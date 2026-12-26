package com.syamagents.tool;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Service;

import com.syamagents.model.OrderEntity;
import com.syamagents.service.OrderService;

@Service
public class OrderTools {

    private OrderService orderService;;

    public OrderTools(OrderService orderService) {
        this.orderService = orderService;
    }

    @Tool("Get the current status and delivery information for an order")
    public OrderEntity getOrderStatus(String orderId) {
        System.out.println("TOOL CALLED -> getOrderStatus(" + orderId + ")");
        return orderService.getOrderStatus(orderId);
    }

    @Tool("Cancel an order")
    public OrderEntity cancelOrder(String orderId) {
        System.out.println("TOOL CALLED -> cancelOrder(" + orderId + ")");
        return orderService.cancelOrder(orderId);
    }


}
