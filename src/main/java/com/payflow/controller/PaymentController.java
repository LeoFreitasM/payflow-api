
package com.payflow.controller;

import com.payflow.dto.request.CreatePaymentRequest;
import com.payflow.dto.response.PaymentResponse;
import com.payflow.enums.PaymentStatus;
import com.payflow.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Pagamentos", description = "Operações de criação e consulta de pagamentos")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Criar pagamento",
            description = "Cria um pagamento via PIX e solicita sua geração ao gateway."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Dados necessários para criar um pagamento",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "Pagamento PIX",
                            value = """
                                    {
                                      "amount": 100.00,
                                      "description": "Compra de produto"
                                    }
                                    """
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Pagamento criado com sucesso",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "500", description = "Erro interno ao processar pagamento")
    })
    public PaymentResponse create(@Valid @RequestBody CreatePaymentRequest request) {
        return paymentService.create(request);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consultar pagamento",
            description = "Busca os dados de um pagamento pelo seu identificador."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Pagamento encontrado",
                    content = @Content(schema = @Schema(implementation = PaymentResponse.class))
            ),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado")
    })
    public PaymentResponse findById(
            @Parameter(description = "Identificador do pagamento", example = "1")
            @PathVariable Long id) {
        return paymentService.findById(id);
    }

    @GetMapping
    @Operation(
            summary = "Listar pagamentos",
            description = "Lista os pagamentos cadastrados. Permite filtrar pelo status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
    })
    public List<PaymentResponse> findAll(
            @Parameter(
                    description = "Filtrar pagamentos por status",
                    example = "PENDING"
            )
            @RequestParam(required = false) PaymentStatus status) {
        return paymentService.findAll(status);
    }
}
