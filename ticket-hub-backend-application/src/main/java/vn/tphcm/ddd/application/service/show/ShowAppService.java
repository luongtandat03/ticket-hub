/*
 * @ (#) SeatAppService.java       1.0     11/20/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.application.service.show;
/*
 * @author: Luong Tan Dat
 * @date: 11/20/2026
 */

import vn.tphcm.ddd.application.dto.response.HoldResponse;
import vn.tphcm.ddd.application.dto.response.SeatBookingResponse;
import vn.tphcm.ddd.application.dto.response.SeatResponse;
import vn.tphcm.ddd.application.dto.response.ShowResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowAppService {
    List<ShowResponse> getShows(String ticketId);

    List<SeatResponse> getSeats(String showId);

    HoldResponse hold(String showId, List<String> seatIds);

    void releaseHold(String holdId);

    SeatBookingResponse book(String holdId);

    ShowResponse createShow(String ticketId, LocalDateTime startTime, List<SeatBlock> blocks);

    record SeatBlock(String section, String ticketItemId, List<SeatRow> rows) {
    }

    record SeatRow(String label, int seats) {
    }
}
