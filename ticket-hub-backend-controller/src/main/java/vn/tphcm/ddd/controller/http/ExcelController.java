/*
 * @ (#) ExcelController.java       1.0     9/25/2026
 *
 * Copyright (c) 2026. All rights reserved.
 */

package vn.tphcm.ddd.controller.http;
/*
 * @author: Luong Tan Dat
 * @date: 9/25/2026
 */

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import vn.tphcm.ddd.application.dto.response.ExportJobResponse;
import vn.tphcm.ddd.application.exception.NotFoundException;
import vn.tphcm.ddd.application.service.excel.ExportExcelService;
import vn.tphcm.ddd.controller.dto.ApiResponse;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class ExcelController {
    private final ExportExcelService exportExcelService;

    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    @PostMapping("/export")
    public void exportData(HttpServletResponse response,
                           @RequestParam("nTable") String nTable) throws IOException {
        exportExcelService.exportData(response, nTable);
    }

    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    @PostMapping("/exportWithThread")
    public void exportDataWithThread(HttpServletResponse response,@RequestParam("nTable") String nTable) throws IOException {
        exportExcelService.exportDataWithThread(response, nTable);
    }

    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    @PostMapping("/export/jobs")
    public ApiResponse<ExportJobResponse> requestExport(@RequestParam("nTable") String nTable) {
        return ApiResponse.ok("Export started", exportExcelService.requestExport(nTable));
    }

    @PreAuthorize("hasRole('ADMIN') and authentication.name == 'admin'")
    @GetMapping("/export/jobs/{jobId}")
    public ApiResponse<ExportJobResponse> exportJob(@PathVariable("jobId") String jobId) {
        ExportJobResponse job = exportExcelService.getExportJob(jobId);
        if (job == null) {
            throw new NotFoundException("Export job not found or expired");
        }
        return ApiResponse.ok("Export job", job);
    }
}
