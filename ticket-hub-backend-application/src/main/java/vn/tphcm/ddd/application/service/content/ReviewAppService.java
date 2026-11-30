/*
 * @ (#) ReviewAppService.java       1.0     11/26/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.content;
/*
 * @author: Luong Tan Dat
 * @date: 11/26/2026
 */

import vn.tphcm.ddd.application.dto.PageResponse;
import vn.tphcm.ddd.application.dto.response.ReviewResponse;

public interface ReviewAppService {
    void submit(int rating, String name, String email, String comment);

    PageResponse<ReviewResponse> listShown(int page, int size);

    PageResponse<ReviewResponse> listWaiting(int page, int size);

    void approve(String reviewId);
}
