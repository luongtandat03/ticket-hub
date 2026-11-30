/*
 * @ (#) DiscountController.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.tphcm.ddd.application.dto.response.DiscountResponse;
import vn.tphcm.ddd.application.service.discount.DiscountAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.DiscountCheckRequest;
import vn.tphcm.ddd.controller.ratelimit.RateLimit;

/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */
@RestController
@RequiredArgsConstructor
public class DiscountController {
    private final DiscountAppService discountAppService;

    @PostMapping("/discounts/check")
    @RateLimit(limit = 10, windowSeconds = 60)
    public ApiResponse<DiscountResponse> check(@Valid @RequestBody DiscountCheckRequest request) {
        return ApiResponse.ok("Valid code", discountAppService.check(request.getCode(), request.getAmount()));
    }
}
