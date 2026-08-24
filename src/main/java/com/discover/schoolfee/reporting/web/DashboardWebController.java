package com.discover.schoolfee.reporting.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardWebController {
    @GetMapping("/ui/dashboard")
    public String dashboard(){ return "redirect:/ui/reporting/dashboard"; }
}
