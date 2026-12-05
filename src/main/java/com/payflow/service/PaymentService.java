package com.payflow.service;

import com.payflow.dto.request.CreatePaymentRequest;
import com.payflow.dto.response.PaymentResponse;
import com.payflow.entity.Payment;
import com.payflow.enums.PaymentStatus;
import com.payflow.exception.PaymentIntegrationException;
import com.payflow.exception.ResourceNotFoundException;
import com.payflow.integration.juntossefaz.JuntosSeFazClient;
import com.payflow.integration.juntossefaz.JuntosSeFazResponse;
import com.payflow.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentRepository repository;
    private final JuntosSeFazClient gatewayClient;
    private final String gatewayToken;

    public PaymentService(PaymentRepository repository, JuntosSeFazClient gatewayClient,
                          @Value("${juntos-se-faz.token}") String gatewayToken) {
        this.repository = repository;
        this.gatewayClient = gatewayClient;
        this.gatewayToken = gatewayToken;
    }

    public PaymentResponse create(CreatePaymentRequest request) {
        if (gatewayToken == null || gatewayToken.isBlank()) {
            throw new PaymentIntegrationException("Configure o token do ambiente Staging em JUNTOS_SEFAZ_TOKEN.");
        }

        String reference = "PAY-" + UUID.randomUUID();
        Payment payment = repository.save(new Payment(request.amount(), request.description(), reference));

        try {
            JuntosSeFazResponse response = gatewayClient.createPix(
                    request.amount(), request.description(), reference);
            if (response == null || response.id() == null) {
                throw new PaymentIntegrationException("O gateway retornou uma resposta inválida.");
            }

            payment.updateProviderData(response.id(), response.pix_code(), mapStatus(response.status()));
            return PaymentResponse.from(repository.save(payment));
        } catch (RuntimeException ex) {
            payment.updateProviderData(null, null, PaymentStatus.FAILED);
            repository.save(payment);
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public PaymentResponse findById(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não encontrado."));
        return PaymentResponse.from(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> findAll(PaymentStatus status) {
        List<Payment> payments = status == null
                ? repository.findAllByOrderByCreatedAtDesc()
                : repository.findByStatusOrderByCreatedAtDesc(status);
        return payments.stream().map(PaymentResponse::from).toList();
    }

    private PaymentStatus mapStatus(String status) {
        if (status == null) return PaymentStatus.PENDING;
        return switch (status.toLowerCase()) {
            case "approved", "confirmed" -> PaymentStatus.APPROVED;
            case "declined" -> PaymentStatus.DECLINED;
            case "failed" -> PaymentStatus.FAILED;
            default -> PaymentStatus.PENDING;
        };
    }
}
