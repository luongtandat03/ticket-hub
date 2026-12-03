/*
 * @ (#) SupportController.java       1.0     12/3/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 12/3/2026
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.tphcm.ddd.application.service.support.SupportAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.ContactRequest;
import vn.tphcm.ddd.controller.dto.request.NewsletterRequest;
import vn.tphcm.ddd.controller.ratelimit.RateLimit;

@RestController
@RequiredArgsConstructor
public class SupportController {
    private final SupportAppService supportAppService;

    @PostMapping("/contact")
    @RateLimit(limit = 5, windowSeconds = 60)
    public ApiResponse<Void> contact(@Valid @RequestBody ContactRequest request) {
        supportAppService.sendContactMessage(request.getName(), request.getEmail(), request.getPhone(), request.getMessage());
        return ApiResponse.ok("Message sent", null);
    }

    @PostMapping("/newsletter")
    @RateLimit(limit = 5, windowSeconds = 60)
    public ApiResponse<Void> subscribe(@Valid @RequestBody NewsletterRequest request) {
        supportAppService.subscribe(request.getEmail());
        return ApiResponse.ok("Subscribed", null);
    }

}
