/*
 * @ (#) MyOrderController.java       1.0     11/23/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 11/23/2026
 */

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.tphcm.ddd.application.dto.response.SingerResponse;
import vn.tphcm.ddd.application.service.ticket.TicketAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SingerController {
    private final TicketAppService ticketAppService;

    @GetMapping("/singers")
    public ApiResponse<List<SingerResponse>> singers(@RequestParam(value = "q", required = false) String q) {
        return ApiResponse.ok("Get singers success", ticketAppService.listSingers(q));
    }
}
