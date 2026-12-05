package com.payflow.integration.juntossefaz;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JuntosSeFazResponse(
        BigDecimal amount,
        String id,
        String status,
        String pix_code,
        String reference
) {}
