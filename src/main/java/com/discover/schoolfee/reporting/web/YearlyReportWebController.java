package com.discover.schoolfee.reporting.web;

import com.discover.schoolfee.reporting.application.ReportingApplicationService;
import com.discover.schoolfee.reporting.application.YearlyReportApplicationService;
import com.discover.schoolfee.school.repository.GradeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/ui/billing/yearly-reports")
public class YearlyReportWebController {
    private final YearlyReportApplicationService service;
    private final ReportingApplicationService reporting;
    private final GradeRepository grades;

    public YearlyReportWebController(YearlyReportApplicationService service,
                                     ReportingApplicationService reporting,
                                     GradeRepository grades) {
        this.service = service;
        this.reporting = reporting;
        this.grades = grades;
    }

    @GetMapping("/grades/{gradeId}")
    public String gradeDetail(@PathVariable Long gradeId,
                              @RequestParam Long academicYearId,
                              @RequestParam(required = false) String before,
                              @RequestParam(required = false) String after,
                              Model model) {
        var years = reporting.academicYears();
        var gradeOptions = grades.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "displayOrder"))
                .stream().filter(g -> g.isActive()).toList();
        model.addAttribute("years", years);
        model.addAttribute("grades", gradeOptions);
        model.addAttribute("selectedAcademicYearId", academicYearId);
        model.addAttribute("selectedGradeId", gradeId);
        model.addAttribute("report", service.gradeReport(academicYearId, gradeId, before, after));
        return "billing/yearly-grade-collection-report";
    }

    @GetMapping("/students/{studentId}")
    public String studentReport(@PathVariable Long studentId,
                                @RequestParam Long academicYearId,
                                @RequestParam Long gradeId,
                                @RequestParam(required = false) String returnBefore,
                                @RequestParam(required = false) String returnAfter,
                                Model model) {
        // Student Collection Report is shared with Monthly Reports; returnContext makes Back deterministic.
        return "redirect:/ui/billing/monthly-reports/students/" + studentId
                + "?academicYearId=" + academicYearId + "&gradeId=" + gradeId
                + (returnBefore == null ? "" : "&returnBefore=" + java.net.URLEncoder.encode(returnBefore, java.nio.charset.StandardCharsets.UTF_8))
                + (returnAfter == null ? "" : "&returnAfter=" + java.net.URLEncoder.encode(returnAfter, java.nio.charset.StandardCharsets.UTF_8))
                + "&returnContext=YEARLY";
    }

}
