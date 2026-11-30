/*
 * @ (#) DiscountCheckRequest.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class DiscountCheckRequest {
    @NotBlank
    @Size(max = 32)
    private String code;

    @NotNull
    @DecimalMin("0")
    private BigDecimal amount;

}
