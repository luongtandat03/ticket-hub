/*
 * @ (#) CreateShowRequest.java       1.0     11/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 11/21/2026
 */

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class CreateShowRequest {
    @NotNull
    @Future
    private LocalDateTime startTime;

    @NotEmpty
    private List<@Valid Block> blocks;

    @Getter
    public static class Block {
        @NotBlank
        @Size(max = 20)
        private String section;

        @NotBlank
        private String ticketItemId;

        @NotEmpty
        private List<@Valid Row> rows;
    }

    @Getter
    public static class Row {
        @NotBlank
        @Size(max = 5)
        private String label;

        @Min(1)
        @Max(100)
        private int seats;
    }
}
