package com.discover.schoolfee.reporting.api;

import com.discover.schoolfee.reporting.application.MonthlyReportApplicationService;
import com.discover.schoolfee.reporting.application.ReportingApplicationService;
import com.discover.schoolfee.reporting.dto.MonthlyReportDtos.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing/monthly-reports")
public class MonthlyReportRestController {
    private final MonthlyReportApplicationService service;
    private final ReportingApplicationService reporting;

    public MonthlyReportRestController(MonthlyReportApplicationService service,
                                       ReportingApplicationService reporting) {
        this.service = service;
        this.reporting = reporting;
    }

    @GetMapping
    public GradeCollectionReport report(@RequestParam(required = false) Long academicYearId,
                                        @RequestParam Integer billingMonth) {
        return service.gradeReport(academicYearId, billingMonth);
    }

    @GetMapping("/months")
    public List<MonthOption> months(@RequestParam(required = false) Long academicYearId) {
        Long id = academicYearId;
        if (id == null) {
            var years = reporting.academicYears();
            if (years.isEmpty()) return List.of();
            id = years.get(0).id();
        }
        return service.months(id);
    }

    @GetMapping("/grades/{gradeId}")
    public GradeCollectionDetailPage gradeDetail(@PathVariable Long gradeId,
                                                  @RequestParam Long academicYearId,
                                                  @RequestParam Integer billingMonth,
                                                  @RequestParam(required = false) String before,
                                                  @RequestParam(required = false) String after) {
        return service.gradeDetail(academicYearId, gradeId, billingMonth, before, after);
    }
    @GetMapping("/students/{studentId}")
    public StudentCollectionReport studentReport(@PathVariable Long studentId,
                                                 @RequestParam Long academicYearId,
                                                 @RequestParam Long gradeId) {
        return service.studentReport(academicYearId, gradeId, studentId, null, null, null);
    }

}
