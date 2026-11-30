/*
 * @ (#) TicketAppServiceImpl.java       1.0     9/15/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.ticket.impl;
/*
 * @author: Luong Tan Dat
 * @date: 9/15/2026
 */

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vn.tphcm.ddd.application.dto.response.SingerResponse;
import vn.tphcm.ddd.application.dto.response.TicketListResponse;
import vn.tphcm.ddd.application.dto.response.TicketOrderResponse;
import vn.tphcm.ddd.application.dto.response.TicketResponse;
import vn.tphcm.ddd.application.exception.InvalidInputException;
import vn.tphcm.ddd.application.exception.NotFoundException;
import vn.tphcm.ddd.application.mapper.TicketMapper;
import vn.tphcm.ddd.application.service.authentication.TokenAppService;
import vn.tphcm.ddd.application.service.order.TicketOrderAppService;
import vn.tphcm.ddd.application.service.ticket.TicketAppService;
import vn.tphcm.ddd.application.service.ticket.cache.TicketAppCacheService;
import vn.tphcm.ddd.application.util.UploadImageUtil;
import vn.tphcm.ddd.domain.model.Ticket;
import vn.tphcm.ddd.domain.service.TicketDomainService;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

import static java.nio.charset.StandardCharsets.UTF_8;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "TICKET-APP-SERVICE")
public class TicketAppServiceImpl implements TicketAppService {
    private final TicketAppCacheService ticketAppCacheService;
    private final TicketDomainService ticketDomainService;
    private final TicketMapper ticketMapper;
    private final UploadImageUtil uploadImageUtil;
    private final TransactionTemplate transactionTemplate;
    private final TicketOrderAppService ticketOrderAppService;

    private static final int SIZE = 320;
    private final TokenAppService tokenAppService;

    @Value("${ticket.qr-secret}")
    private String secret;

    @Override
    public TicketResponse createTicket(String name, String description, String artist, String city,
            LocalDateTime startTime, LocalDateTime endTime, InputStream content, long size, String contentType) {
        if (startTime == null || endTime == null || !startTime.isBefore(endTime)) {
            throw new InvalidInputException("startTime must be before endTime");
        }

        Ticket t = new Ticket();
        t.setName(name);
        t.setDescription(description);
        t.setArtist(artist);
        t.setCity(city);
        t.setStartTime(startTime);
        t.setEndTime(endTime);
        t.setStatus(1);
        String imageUrl = uploadImageUtil.uploadImage(content, size, contentType);
        t.setImageUrl(imageUrl);

        Ticket saved;
        try {
            saved = transactionTemplate.execute(status -> ticketDomainService.save(t));
        } catch (RuntimeException e) {
            deleteQuietly(imageUrl);
            throw e;
        }

        ticketAppCacheService.evictTicketsByStatus(1);

        return ticketMapper.toResponse(saved);
    }

    @Override
    public TicketResponse getTicketById(String ticketId) {
        Ticket ticket = ticketDomainService.getTicketById(ticketId);

        return ticketMapper.toResponse(ticket);
    }

    @Override
    public TicketListResponse getTicketsByStatus(Integer status, Long version) {
        return ticketAppCacheService.getTicketsByStatus(status, version);
    }

    @Override
    public byte[] qrCode(String jwt, String orderNumber) {
        TicketOrderResponse order = find(orderNumber);

        String userId = tokenAppService.validateAndGetUserId(jwt, 1);

        if (order == null || !userId.equals(order.getUserId())) {
            throw new NotFoundException("Order not found");
        }

        if (order.getOrderStatus() != 1) {
            throw new InvalidInputException("The ticket is ready once the order is paid");
        }

        try {
            var matrix = new QRCodeWriter().encode(orderNumber + "." + sign(orderNumber), BarcodeFormat.QR_CODE, SIZE,
                    SIZE);
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", png);
            return png.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Could not draw the QR code", e);
        }
    }

    @Override
    public TicketOrderResponse verify(String code) {
        int dot = code.lastIndexOf('.');
        if (dot < 1) {
            throw new InvalidInputException("Not a TicketHub code");
        }

        String orderNumber = code.substring(0, dot);

        if (!MessageDigest.isEqual(sign(orderNumber).getBytes(UTF_8), code.substring(dot + 1).getBytes(UTF_8))) {
            throw new InvalidInputException("Invalid ticket code");
        }

        TicketOrderResponse order = find(orderNumber);
        if (order == null || order.getOrderStatus() != 1) {
            throw new InvalidInputException("This ticket is not paid");
        }
        return order;
    }

    @Override
    public List<SingerResponse> listSingers(String q) {
        String query = q == null ? "" : q.trim().toLowerCase();
        Map<String, TicketResponse> next = new LinkedHashMap<>();
        getTicketsByStatus(1, null).getTicketList().stream()
                .filter(ticket -> ticket.getArtist() != null && ticket.getArtist().toLowerCase().contains(query))
                .filter(ticket -> ticket.getEndTime() == null
                        || ticket.getEndTime().isAfter(LocalDateTime.now(ZoneId.systemDefault())))
                .sorted(Comparator.comparing(TicketResponse::getStartTime,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .forEach(ticket -> next.putIfAbsent(ticket.getArtist(), ticket));
        return next.values().stream()
                .map(ticket -> SingerResponse.builder()
                        .name(ticket.getArtist())
                        .imageUrl(ticket.getImageUrl())
                        .ticketId(ticket.getId())
                        .city(ticket.getCity())
                        .startTime(ticket.getStartTime())
                        .endTime(ticket.getEndTime())
                        .minPrice(ticket.getMinPrice())
                        .build())
                .toList();
    }

    private void deleteQuietly(String imageUrl) {
        try {
            uploadImageUtil.delete(imageUrl);
        } catch (RuntimeException e) {
            log.warn("Could not delete orphan image {}, the cleanup job will retry", imageUrl, e);
        }
    }

    private TicketOrderResponse find(String orderNumber) {
        try {
            return ticketOrderAppService.findByOrderNumber(orderNumber);
        } catch (RuntimeException e) {
            throw new NotFoundException("Order not found");
        }
    }

    private String sign(String orderNumber) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(UTF_8), "HmacSHA256"));
            byte[] signature = Arrays.copyOf(mac.doFinal(orderNumber.getBytes(UTF_8)), 16);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
