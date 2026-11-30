/*
 * @ (#) TicketController.java       1.0     9/15/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 9/15/2026
 */

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.tphcm.ddd.application.dto.response.TicketListResponse;
import vn.tphcm.ddd.application.dto.response.TicketResponse;
import vn.tphcm.ddd.application.service.ticket.TicketAppService;
import vn.tphcm.ddd.controller.dto.ApiResponse;
import vn.tphcm.ddd.controller.dto.request.TicketRequest;

import java.io.IOException;
import java.io.InputStream;

import static org.springframework.http.HttpStatus.OK;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ticket")
@Slf4j(topic = "TICKET-CONTROLLER")
public class TicketController {
    private final TicketAppService ticketAppService;

    @GetMapping("/{ticketId}")
    public ApiResponse<TicketResponse> getTicket(@PathVariable("ticketId") String ticketId) {
        return ApiResponse.<TicketResponse>builder()
                .status(OK.value())
                .message("Get Ticket Success")
                .data(ticketAppService.getTicketById(ticketId))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @GetMapping
    public ApiResponse<TicketListResponse> getTicketByStatus(
            @RequestParam(value = "version", required = false) Long version,
            @RequestParam(value = "status", defaultValue = "1") Integer status
    ) {
        return ApiResponse.<TicketListResponse>builder()
                .status(OK.value())
                .message("Get Ticket Success")
                .data(ticketAppService.getTicketsByStatus(status, version))
                .timestamp(System.currentTimeMillis())
                .build();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    public ApiResponse<TicketResponse> createTicket(@Valid @ModelAttribute TicketRequest request,
                                                    @RequestParam("file") MultipartFile file) throws IOException {
        try (InputStream content = file.getInputStream()) {
            return ApiResponse.<TicketResponse>builder()
                    .status(OK.value())
                    .message("Create Ticket Success")
                    .data(ticketAppService.createTicket(request.getName(),
                            request.getDescription(),
                            request.getArtist(),
                            request.getCity(),
                            request.getStartTime(),
                            request.getEndTime(),
                            content,
                            file.getSize(),
                            file.getContentType()))
                    .timestamp(System.currentTimeMillis())
                    .build();
        }
    }

//    @PostMapping(value = "/{ticketId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
//    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
//    public ApiResponse<TicketResponse> uploadImage(@PathVariable("ticketId") String ticketId,
//                                                   @RequestParam("file") MultipartFile file) throws IOException {
//        log.info("Upload image");
//
//        try (InputStream content = file.getInputStream()) {
//            return ApiResponse.<TicketResponse>builder()
//                    .status(OK.value())
//                    .message("Upload ticket image success")
//                    .data(ticketAppService.uploadImage(ticketId, content, file.getSize(), file.getContentType()))
//                    .timestamp(System.currentTimeMillis())
//                    .build();
//        }
//    }
}
