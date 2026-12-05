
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository repository;

    @Mock
    private JuntosSeFazClient gatewayClient;

    private PaymentService service;

    private final BigDecimal amount = new BigDecimal("100.00");
    private final String description = "Teste de pagamento";

    @BeforeEach
    void setUp() {
        service = new PaymentService(repository, gatewayClient, "token-teste");
    }

    @Test
    void shouldCreatePaymentSuccessfully() {
        CreatePaymentRequest request =
                new CreatePaymentRequest(amount, description);

        JuntosSeFazResponse gatewayResponse =
                new JuntosSeFazResponse(
                        amount, "gateway-123", "approved",
                        "pix-code", "reference"
                );

        when(repository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(gatewayClient.createPix(eq(amount), eq(description), anyString()))
                .thenReturn(gatewayResponse);

        PaymentResponse response = service.create(request);

        assertEquals(amount, response.amount());
        assertEquals(description, response.description());
        assertEquals(PaymentStatus.APPROVED, response.status());
        assertEquals("gateway-123", response.providerPaymentId());
        assertEquals("pix-code", response.pixCode());

        verify(repository, times(2)).save(any(Payment.class));
        verify(gatewayClient).createPix(eq(amount), eq(description), anyString());
    }

    @Test
    void shouldThrowExceptionWhenGatewayTokenIsMissing() {
        PaymentService serviceWithoutToken =
                new PaymentService(repository, gatewayClient, "");

        CreatePaymentRequest request =
                new CreatePaymentRequest(amount, description);

        assertThrows(
                PaymentIntegrationException.class,
                () -> serviceWithoutToken.create(request)
        );

        verifyNoInteractions(repository, gatewayClient);
    }

    @Test
    void shouldMarkPaymentAsFailedWhenGatewayResponseIsInvalid() {
        CreatePaymentRequest request =
                new CreatePaymentRequest(amount, description);

        when(repository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(gatewayClient.createPix(eq(amount), eq(description), anyString()))
                .thenReturn(null);

        assertThrows(
                PaymentIntegrationException.class,
                () -> service.create(request)
        );

        ArgumentCaptor<Payment> captor =
                ArgumentCaptor.forClass(Payment.class);

        verify(repository, times(2)).save(captor.capture());

        Payment savedPayment = captor.getAllValues().get(1);

        assertEquals(PaymentStatus.FAILED, savedPayment.getStatus());
    }

    @Test
    void shouldMarkPaymentAsFailedWhenGatewayThrowsException() {
        CreatePaymentRequest request =
                new CreatePaymentRequest(amount, description);

        when(repository.save(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(gatewayClient.createPix(eq(amount), eq(description), anyString()))
                .thenThrow(new PaymentIntegrationException("Gateway indisponível"));

        assertThrows(
                PaymentIntegrationException.class,
                () -> service.create(request)
        );

        ArgumentCaptor<Payment> captor =
                ArgumentCaptor.forClass(Payment.class);

        verify(repository, times(2)).save(captor.capture());

        Payment savedPayment = captor.getAllValues().get(1);

        assertEquals(PaymentStatus.FAILED, savedPayment.getStatus());
    }

    @Test
    void shouldFindPaymentById() {
        Payment payment = new Payment(amount, description, "PAY-123");

        when(repository.findById(1L)).thenReturn(Optional.of(payment));

        PaymentResponse response = service.findById(1L);

        assertEquals(amount, response.amount());
        assertEquals(description, response.description());

        verify(repository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenPaymentDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        verify(repository).findById(99L);
    }

    @Test
    void shouldFindAllPaymentsWithoutStatusFilter() {
        Payment payment = new Payment(amount, description, "PAY-123");

        when(repository.findAllByOrderByCreatedAtDesc())
                .thenReturn(List.of(payment));

        List<PaymentResponse> responses = service.findAll(null);

        assertEquals(1, responses.size());
        assertEquals(amount, responses.get(0).amount());

        verify(repository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void shouldFindPaymentsByStatus() {
        Payment payment = new Payment(amount, description, "PAY-123");

        when(repository.findByStatusOrderByCreatedAtDesc(PaymentStatus.PENDING))
                .thenReturn(List.of(payment));

        List<PaymentResponse> responses =
                service.findAll(PaymentStatus.PENDING);

        assertEquals(1, responses.size());
        assertEquals(PaymentStatus.PENDING, responses.get(0).status());

        verify(repository).findByStatusOrderByCreatedAtDesc(
                PaymentStatus.PENDING
        );
    }
}
