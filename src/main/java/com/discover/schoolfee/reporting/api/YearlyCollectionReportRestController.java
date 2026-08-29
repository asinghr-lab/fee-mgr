package com.discover.schoolfee.reporting.api;

import com.discover.schoolfee.reporting.application.YearlyCollectionReportApplicationService;
import com.discover.schoolfee.reporting.dto.YearlyCollectionReportDtos.YearlyCollectionReport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/billing/yearly-collection-reports")
public class YearlyCollectionReportRestController {
    private final YearlyCollectionReportApplicationService service;

    public YearlyCollectionReportRestController(YearlyCollectionReportApplicationService service) {
        this.service = service;
    }

    @GetMapping
    public YearlyCollectionReport report(@RequestParam Long academicYearId) {
        return service.report(academicYearId);
    }
}
