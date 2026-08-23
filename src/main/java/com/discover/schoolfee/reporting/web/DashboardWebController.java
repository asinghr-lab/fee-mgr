package com.discover.schoolfee.reporting.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardWebController {

    @GetMapping("/ui/dashboard")
    public String dashboard(
            Authentication authentication) {

        boolean admin =
                authentication.getAuthorities()
                        .stream()
                        .anyMatch(a ->
                                a.getAuthority()
                                        .equals("ROLE_ADMIN"));

        if (admin) {
            return "redirect:/ui/dashboard/admin";
        }

        return "redirect:/ui/dashboard/staff";
    }

    @GetMapping("/ui/dashboard/admin")
    public String adminDashboard() {
        return "dashboard/admin";
    }

    @GetMapping("/ui/dashboard/staff")
    public String staffDashboard() {
        return "dashboard/staff";
    }
}