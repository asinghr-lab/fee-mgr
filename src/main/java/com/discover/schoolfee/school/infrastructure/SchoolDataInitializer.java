package com.discover.schoolfee.school.infrastructure;

import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class SchoolDataInitializer {
    @Bean
    CommandLineRunner initializeSchool(
            AcademicYearRepository years,
            GradeRepository grades,
            FeeComponentRepository components,
            FeeStructureRepository structures,
            FeeStructureVersionRepository versions,
            FeeStructureItemRepository items) {
        return args -> {
            years.findByCode("2026-27").orElseGet(() -> years.save(
                    new AcademicYear("2026-27", "Academic Year 2026-27",
                            LocalDate.of(2026, 4, 1), LocalDate.of(2027, 3, 31), true)));

            if (grades.count() == 0) {
                grades.save(new Grade("NUR", "Nursery", 1, "A", true));
                grades.save(new Grade("LKG", "LKG", 2, "A", true));
                grades.save(new Grade("UKG", "UKG", 3, "A", true));
                grades.save(new Grade("G1", "Grade 1", 4, "A", true));
            }

            FeeComponent tuition = components.findByCode("TUITION").orElseGet(() ->
                    components.save(new FeeComponent("TUITION", "Tuition Fee",
                            "Regular tuition fee", true)));
            components.findByCode("TRANSPORT").orElseGet(() ->
                    components.save(new FeeComponent("TRANSPORT", "Transport Fee",
                            "Monthly transport fee", true)));
            components.findByCode("ANNUAL").orElseGet(() ->
                    components.save(new FeeComponent("ANNUAL", "Annual Charges",
                            "Annual charges", true)));

            if (structures.findByCode("STANDARD").isEmpty()) {
                FeeStructure s = structures.save(new FeeStructure(
                        "STANDARD", "Standard Fee Structure", "Default structure for demonstration"));
                FeeStructureVersion v = versions.save(new FeeStructureVersion(
                        1, "Standard Fee Structure", s));
                items.save(new FeeStructureItem(v, tuition,
                        new BigDecimal("5000.00"), FeeFrequency.MONTHLY, 1));

                grades.findAll().forEach(g -> g.linkFeeStructureVersion(v));
            }
        };
    }
}
