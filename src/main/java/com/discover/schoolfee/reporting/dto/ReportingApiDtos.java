package com.discover.schoolfee.reporting.dto;

import java.time.LocalDate;

public final class ReportingApiDtos {
    private ReportingApiDtos() {}
    public record AcademicYearOption(Long id, String code, String name, LocalDate startDate, LocalDate endDate) {}
}
