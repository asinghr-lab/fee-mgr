package com.discover.schoolfee.reporting.web;

import com.discover.schoolfee.reporting.application.ReportingApplicationService;
import com.discover.schoolfee.reporting.application.YearlyCollectionReportApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/ui/billing/yearly-reports")
public class YearlyCollectionReportWebController {
    private final YearlyCollectionReportApplicationService service;
    private final ReportingApplicationService reporting;

    public YearlyCollectionReportWebController(YearlyCollectionReportApplicationService service,
                                               ReportingApplicationService reporting) {
        this.service = service;
        this.reporting = reporting;
    }

    @GetMapping
    public String report(@RequestParam(required = false) Long academicYearId, Model model) {
        var years = reporting.academicYears();
        Long selectedYear = academicYearId != null
                ? academicYearId
                : (years.isEmpty() ? null : years.get(0).id());

        model.addAttribute("years", years);
        model.addAttribute("selectedAcademicYearId", selectedYear);
        if (selectedYear != null) {
            model.addAttribute("report", service.report(selectedYear));
        }
        return "billing/yearly-collection-report";
    }
}
