package com.discover.schoolfee.reporting.web;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.application.ReportingApplicationService;
import com.discover.schoolfee.school.repository.GradeRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/ui/reporting")
public class ReportingWebController {
    private final ReportingApplicationService service;
    private final GradeRepository grades;
    public ReportingWebController(ReportingApplicationService service, GradeRepository grades){this.service=service;this.grades=grades;}

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required=false) Long academicYearId, Model model){
        var years=service.academicYears();
        var selected=academicYearId!=null?academicYearId:(years.isEmpty()?null:years.get(0).id());
        model.addAttribute("years",years);
        model.addAttribute("selectedAcademicYearId",selected);
        if(selected!=null) model.addAttribute("dashboard",service.dashboard(selected, LocalDate.now()));
        return "reporting/dashboard";
    }

    @GetMapping("/student/{studentId}/ytd")
    public String studentYtd(@PathVariable Long studentId,@RequestParam(required=false) Long academicYearId,Model model){
        var years=service.academicYears();
        var selected=academicYearId!=null?academicYearId:(years.isEmpty()?null:years.get(0).id());
        model.addAttribute("years",years); model.addAttribute("selectedAcademicYearId",selected);
        model.addAttribute("report",service.studentYtd(studentId,selected,LocalDate.now()));
        return "reporting/student-ytd";
    }

    @GetMapping("/invoices")
    public String invoices(@RequestParam(defaultValue="ISSUED") InvoiceStatus status,@RequestParam(required=false) Long gradeId,@RequestParam(required=false) Integer month,@RequestParam(defaultValue="") String search,@RequestParam(required=false) String before,@RequestParam(required=false) String after,Model model){
        model.addAttribute("status",status); model.addAttribute("gradeId",gradeId); model.addAttribute("month",month); model.addAttribute("search",search); model.addAttribute("grades",grades.findAll(org.springframework.data.domain.Sort.by("displayOrder").ascending()));
        model.addAttribute("page",service.recent(status,gradeId,month,search,before,after));
        return "reporting/recent-invoices";
    }
}
