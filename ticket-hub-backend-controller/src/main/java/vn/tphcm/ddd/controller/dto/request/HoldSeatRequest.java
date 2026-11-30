/*
 * @ (#) HoldSeatResponse.java       1.0     11/21/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.dto.request;
/*
 * @author: Luong Tan Dat
 * @date: 11/21/2026
 */

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;

import java.util.List;

@Getter
public class HoldSeatRequest {
    @NotEmpty
    @Size(max = 5)
    private List<@NotBlank String> seatIds;
}
