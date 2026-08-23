package com.discover.schoolfee.school.application;

import com.discover.schoolfee.school.dto.SchoolRequests;
import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchoolApplicationServiceTest {
    @Mock AcademicYearRepository years;
    @Mock GradeRepository grades;
    @Mock FeeComponentRepository components;
    @Mock FeeStructureRepository structures;
    @Mock FeeStructureVersionRepository versions;
    @Mock FeeStructureItemRepository structureItems;
    @Mock StudentRepository students;
    @Mock StudentEnrollmentRepository enrollments;

    @InjectMocks SchoolApplicationService service;

    @Test
    void createsAcademicYear() {
        var r = new SchoolRequests.AcademicYearRequest(
                "2026-27", "Academic Year 2026-27",
                LocalDate.of(2026, 4, 1), LocalDate.of(2027, 3, 31), true);
        when(years.findByCode("2026-27")).thenReturn(Optional.empty());
        when(years.save(any())).thenAnswer(i -> i.getArgument(0));

        assertNotNull(service.createYear(r));
        verify(years).save(any(AcademicYear.class));
    }

    @Test
    void rejectsDuplicateGrade() {
        var g = new Grade("G1", "Grade 1", 1, "A", true);
        when(grades.findByCode("G1")).thenReturn(Optional.of(g));
        var r = new SchoolRequests.GradeRequest("G1", "Grade 1", 1, "A", true);

        assertThrows(SchoolExceptions.Duplicate.class, () -> service.createGrade(r));
        verify(grades, never()).save(any());
    }

    @Test
    void createsImmutableFeeStructureVersionWithItems() {
        var c = new FeeComponent("TUITION", "Tuition", "Tuition", true);
        when(structures.findByCode("STANDARD")).thenReturn(Optional.empty());
        when(components.findById(3L)).thenReturn(Optional.of(c));
        when(structures.save(any(FeeStructure.class))).thenAnswer(i -> i.getArgument(0));
        when(versions.save(any(FeeStructureVersion.class))).thenAnswer(i -> i.getArgument(0));
        when(structureItems.save(any(FeeStructureItem.class))).thenAnswer(i -> i.getArgument(0));

        var req = new SchoolRequests.FeeStructureRequest(
                "STANDARD", "Standard Fees", "Demo",
                List.of(new SchoolRequests.FeeItemRequest(
                        3L, new BigDecimal("1000.00"), FeeFrequency.MONTHLY)));

        var result = service.createStructure(req);

        assertEquals("STANDARD", result.getCode());
        assertEquals("Standard Fees", result.getName());
        verify(versions).save(argThat(v -> v.getVersionNumber() == 1 && v.getName().equals("Standard Fees")));
        verify(structureItems).save(argThat(i ->
                i.getAmount().compareTo(new BigDecimal("1000.00")) == 0 &&
                i.getFrequency() == FeeFrequency.MONTHLY));
    }

    @Test
    void createsNextVersionWithoutMutatingPreviousVersion() {
        var c = new FeeComponent("TUITION", "Tuition", "Tuition", true);
        var structure = new FeeStructure("STANDARD", "Standard Fees", "Demo");
        var v1 = new FeeStructureVersion(1, "Standard Fees", structure);

        when(structures.findById(1L)).thenReturn(Optional.of(structure));
        when(versions.findTopByFeeStructureIdOrderByVersionNumberDesc(1L)).thenReturn(Optional.of(v1));
        when(components.findById(3L)).thenReturn(Optional.of(c));
        when(versions.save(any(FeeStructureVersion.class))).thenAnswer(i -> i.getArgument(0));
        when(structureItems.save(any(FeeStructureItem.class))).thenAnswer(i -> i.getArgument(0));

        var req = new SchoolRequests.FeeStructureRequest(
                "STANDARD", "Standard Fees v2", "Updated",
                List.of(new SchoolRequests.FeeItemRequest(
                        3L, new BigDecimal("1200"), FeeFrequency.MONTHLY)));

        var v2 = service.createNewVersion(1L, req);

        assertEquals(2, v2.getVersionNumber());
        assertEquals("Standard Fees v2", v2.getName());
        assertEquals("Standard Fees v2", structure.getName());
        assertEquals("Standard Fees", v1.getName());
        verify(versions).save(argThat(v -> v.getVersionNumber() == 2));
        verify(structureItems).save(argThat(i ->
                i.getAmount().compareTo(new BigDecimal("1200")) == 0));
    }

    @Test
    void inactiveComponentCannotBeAdded() {
        var c = new FeeComponent("OLD", "Old", "", false);
        when(structures.findByCode("S")).thenReturn(Optional.empty());
        when(components.findById(1L)).thenReturn(Optional.of(c));

        var req = new SchoolRequests.FeeStructureRequest(
                "S", "Structure", "",
                List.of(new SchoolRequests.FeeItemRequest(
                        1L, new BigDecimal("100"), FeeFrequency.MONTHLY)));

        assertThrows(IllegalArgumentException.class, () -> service.createStructure(req));
        verify(versions, never()).save(any());
        verify(structureItems, never()).save(any());
    }

    @Test
    void linksFeeStructureVersionToGrade() {
        var g = new Grade("G1", "Grade 1", 1, "A", true);
        var structure = new FeeStructure("S", "Structure", "");
        var v = new FeeStructureVersion(1, "Structure", structure);
        when(grades.findById(1L)).thenReturn(Optional.of(g));
        when(versions.findById(2L)).thenReturn(Optional.of(v));

        service.linkFeeStructureVersion(
                new SchoolRequests.GradeFeeStructureLinkRequest(1L, 2L));

        assertSame(v, g.getFeeStructureVersion());
    }

    @Test
    void preventsDuplicateEnrollment() {
        when(enrollments.existsByStudentIdAndAcademicYearId(1L, 2L)).thenReturn(true);
        var req = new SchoolRequests.EnrollmentRequest(1L, 2L, 3L, LocalDate.now());

        assertThrows(SchoolExceptions.Duplicate.class, () -> service.enroll(req));
        verify(enrollments, never()).save(any());
    }
}
