/*
 * @ (#) ReviewController.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.ReviewResponse;
import vn.tphcm.ddd.application.service.content.ReviewAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.ReviewRequest;
import vn.tphcm.ddd.controller.ratelimit.RateLimit;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewAppService reviewAppService;

    @PostMapping
    @RateLimit(limit = 5, windowSeconds = 60)
    public ApiResponse<Void> submit(@Valid @RequestBody ReviewRequest request) {
        reviewAppService.submit(request.getRating(), request.getName(), request.getEmail(), request.getComment());
        return ApiResponse.ok("Thank you for submitting your review", null);
    }

    @GetMapping
    public ApiResponse<PageResponse<ReviewResponse>> list(@RequestParam(value = "page", defaultValue = "0") int page,
                                                          @RequestParam(value = "size", defaultValue = "12") int size) {
        return ApiResponse.ok("Get reviews success", reviewAppService.listShown(page, size));
    }

    @GetMapping("/waiting")
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public ApiResponse<PageResponse<ReviewResponse>> waiting(@RequestParam(value = "page", defaultValue = "0") int page,
                                                             @RequestParam(value = "size", defaultValue = "50") int size) {
        return ApiResponse.ok("Get waiting reviews success", reviewAppService.listWaiting(page, size));
    }

    @PatchMapping("/{reviewId}/approve")
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public ApiResponse<Void> approve(@PathVariable("reviewId") String reviewId) {
        reviewAppService.approve(reviewId);
        return ApiResponse.ok("Review approved", null);
    }
}
