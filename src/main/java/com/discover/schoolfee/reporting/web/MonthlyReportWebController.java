package com.discover.schoolfee.reporting.web;

import com.discover.schoolfee.reporting.application.MonthlyReportApplicationService;
import com.discover.schoolfee.reporting.application.ReportingApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/ui/billing/monthly-reports")
public class MonthlyReportWebController {
    private final MonthlyReportApplicationService service;
    private final ReportingApplicationService reporting;

    public MonthlyReportWebController(MonthlyReportApplicationService service,
                                      ReportingApplicationService reporting) {
        this.service = service;
        this.reporting = reporting;
    }

    @GetMapping
    public String report(@RequestParam(required = false) Long academicYearId,
                         @RequestParam(required = false) Integer billingMonth,
                         Model model) {
        var years = reporting.academicYears();
        Long selectedYear = academicYearId != null
                ? academicYearId
                : (years.isEmpty() ? null : years.get(0).id());
        Integer selectedMonth = billingMonth;
        if (selectedYear != null) {
        	Integer selectedMonth1 = selectedMonth;
            var months = service.months(selectedYear);
            if (selectedMonth == null || months.stream().noneMatch(m -> m.value().equals(selectedMonth))) {
                selectedMonth1 = months.isEmpty() ? null : months.get(0).value();
            }
        }
        model.addAttribute("years", years);
        model.addAttribute("selectedAcademicYearId", selectedYear);
        model.addAttribute("months", selectedYear == null ? java.util.List.of() : service.months(selectedYear));
        model.addAttribute("selectedBillingMonth", selectedMonth);
        if (selectedYear != null && selectedMonth != null) {
            model.addAttribute("report", service.gradeReport(selectedYear, selectedMonth));
        }
        return "billing/monthly-reports";
    }

    @GetMapping("/grades/{gradeId}")
    public String gradeDetail(@PathVariable Long gradeId,
                              @RequestParam Long academicYearId,
                              @RequestParam Integer billingMonth,
                              @RequestParam(required = false) String before,
                              @RequestParam(required = false) String after,
                              Model model) {
        model.addAttribute("report", service.gradeDetail(academicYearId, gradeId, billingMonth, before, after));
        return "billing/grade-collection-report";
    }
    @GetMapping("/students/{studentId}")
    public String studentReport(@PathVariable Long studentId,
                                @RequestParam Long academicYearId,
                                @RequestParam Long gradeId,
                                @RequestParam(required = false) Integer returnBillingMonth,
                                @RequestParam(required = false) String returnBefore,
                                @RequestParam(required = false) String returnAfter,
                                @RequestParam(required = false) String returnContext,
                                Model model) {
        model.addAttribute("report", service.studentReport(academicYearId, gradeId, studentId,
                returnBillingMonth, returnBefore, returnAfter, returnContext));
        return "billing/student-collection-report";
    }

}
