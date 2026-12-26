package com.syamagents.tool;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import com.syamagents.dto.RefundDecision;
import com.syamagents.model.RefundPolicy;
import com.syamagents.service.RefundService;

@Component
public class RefundTool {

    private RefundService refundService;

    public RefundTool(RefundService refundService) {
        this.refundService = refundService;
    }

    @Tool("Check whether an order is eligible for a refund based on order status")
    public RefundDecision checkRefundEligibility(String orderStatus) {
        System.out.println("\n>>> REFUND TOOL CALLED -> " + orderStatus);
        RefundPolicy policy = refundService.checkEligibility(orderStatus);
        return new RefundDecision(
                policy.isEligible(),
                policy.getMessage());
    }
}
