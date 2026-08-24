package com.discover.schoolfee.reporting.api;

import com.discover.schoolfee.billing.domain.InvoiceStatus;
import com.discover.schoolfee.reporting.application.ReportingApplicationService;
import com.discover.schoolfee.reporting.dto.ReportingApiDtos.AcademicYearOption;
import com.discover.schoolfee.reporting.dto.ReportingDtos.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reporting")
public class ReportingRestController {
    private final ReportingApplicationService service;
    public ReportingRestController(ReportingApplicationService service){this.service=service;}

    @GetMapping("/academic-years")
    public List<AcademicYearOption> academicYears(){ return service.academicYears(); }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(@RequestParam(required=false) Long academicYearId){
        return service.dashboard(academicYearId, LocalDate.now());
    }

    @GetMapping("/students/{studentId}/ytd")
    public StudentYtdReport studentYtd(@PathVariable Long studentId,@RequestParam(required=false) Long academicYearId){
        return service.studentYtd(studentId,academicYearId,LocalDate.now());
    }

    @GetMapping("/invoices/recent")
    public CursorPage<RecentInvoice> recentInvoices(
            @RequestParam(defaultValue="ISSUED") InvoiceStatus status,
            @RequestParam(required=false) Long gradeId,
            @RequestParam(required=false) Integer month,
            @RequestParam(defaultValue="") String search,
            @RequestParam(required=false) String before,
            @RequestParam(required=false) String after){
        return service.recent(status,gradeId,month,search,before,after);
    }
}
