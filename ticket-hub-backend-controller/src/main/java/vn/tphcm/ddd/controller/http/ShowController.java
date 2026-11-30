/*
 * @ (#) ShowController.java       1.0     11/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 11/21/2026
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.tphcm.ddd.application.dto.response.HoldResponse;
import vn.tphcm.ddd.application.dto.response.SeatBookingResponse;
import vn.tphcm.ddd.application.dto.response.SeatResponse;
import vn.tphcm.ddd.application.dto.response.ShowResponse;
import vn.tphcm.ddd.application.service.show.ShowAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.CreateShowRequest;
import vn.tphcm.ddd.controller.dto.request.HoldSeatRequest;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ShowController {
    private final ShowAppService showAppService;

    @GetMapping("/ticket/{ticketId}/shows")
    public ApiResponse<List<ShowResponse>> shows(@PathVariable("ticketId") String ticketId) {
        return ApiResponse.ok("Get shows success", showAppService.getShows(ticketId));
    }

    @PostMapping("/ticket/{ticketId}/shows")
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public ApiResponse<ShowResponse> createShow(@PathVariable("ticketId") String ticketId,
            @Valid @RequestBody CreateShowRequest request) {
        List<ShowAppService.SeatBlock> blocks = request.getBlocks().stream()
                .map(block -> new ShowAppService.SeatBlock(block.getSection(), block.getTicketItemId(),
                        block.getRows().stream().map(row -> new ShowAppService.SeatRow(row.getLabel(), row.getSeats()))
                                .toList()))
                .toList();
        return ApiResponse.ok("Create show success",
                showAppService.createShow(ticketId, request.getStartTime(), blocks));
    }

    @GetMapping("/shows/{showId}/seats")
    public ApiResponse<List<SeatResponse>> seats(@PathVariable("showId") String showId) {
        return ApiResponse.ok("Get seats success", showAppService.getSeats(showId));
    }

    @PostMapping("/shows/{showId}/holds")
    public ApiResponse<HoldResponse> hold(@PathVariable("showId") String showId,
            @Valid @RequestBody HoldSeatRequest request) {
        return ApiResponse.ok("Hold seats success", showAppService.hold(showId, request.getSeatIds()));
    }

    @DeleteMapping("/holds/{holdId}")
    public ApiResponse<Void> releaseHold(@PathVariable("holdId") String holdId) {
        showAppService.releaseHold(holdId);
        return ApiResponse.ok("Release hold success", null);
    }

    @PostMapping("/holds/{holdId}/order")
    public ApiResponse<SeatBookingResponse> book(@PathVariable("holdId") String holdId) {
        return ApiResponse.ok("Book seats success", showAppService.book(holdId));
    }
}
