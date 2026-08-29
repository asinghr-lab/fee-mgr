package com.discover.schoolfee.reporting.api;

import com.discover.schoolfee.reporting.application.YearlyReportApplicationService;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.YearlyGradeCollectionReport;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/billing/yearly-reports")
public class YearlyReportRestController {
    private final YearlyReportApplicationService service;
    public YearlyReportRestController(YearlyReportApplicationService service) { this.service = service; }

    @GetMapping("/grades/{gradeId}")
    public YearlyGradeCollectionReport report(@PathVariable Long gradeId,
                                               @RequestParam Long academicYearId,
                                               @RequestParam(required = false) String before,
                                               @RequestParam(required = false) String after) {
        return service.gradeReport(academicYearId, gradeId, before, after);
    }
}
