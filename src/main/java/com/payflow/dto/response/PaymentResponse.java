
package com.payflow.dto.response;

import com.payflow.entity.Payment;
import com.payflow.enums.PaymentMethod;
import com.payflow.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Dados retornados após a criação ou consulta de um pagamento")
public record PaymentResponse(

        @Schema(description = "Identificador do pagamento", example = "1")
        Long id,

        @Schema(description = "Valor do pagamento", example = "100.00")
        BigDecimal amount,

        @Schema(description = "Moeda utilizada", example = "BRL")
        String currency,

        @Schema(description = "Descrição do pagamento", example = "Compra de produto")
        String description,

        @Schema(description = "Método de pagamento", example = "PIX")
        PaymentMethod method,

        @Schema(description = "Estado atual do pagamento", example = "PENDING")
        PaymentStatus status,

        @Schema(description = "Identificador gerado pelo gateway", example = "gateway-123")
        String providerPaymentId,

        @Schema(description = "Código PIX retornado pelo gateway", example = "000201010212...")
        String pixCode,

        @Schema(description = "Referência única do pagamento", example = "PAY-123")
        String reference,

        @Schema(description = "Data de criação do pagamento", example = "2026-12-04T20:30:00")
        LocalDateTime createdAt

) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getDescription(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getProviderPaymentId(),
                payment.getPixCode(),
                payment.getReference(),
                payment.getCreatedAt()
        );
    }
}
