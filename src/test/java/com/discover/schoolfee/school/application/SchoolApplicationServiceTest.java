package com.discover.schoolfee.school.application;

import com.discover.schoolfee.school.api.SchoolRequests;
import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.infrastructure.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SchoolApplicationServiceTest {
 @Mock AcademicYearRepository years; @Mock GradeRepository grades; @Mock FeeComponentRepository components; @Mock FeeStructureRepository structures; @Mock StudentRepository students; @Mock StudentEnrollmentRepository enrollments;
 @InjectMocks SchoolApplicationService service;
 @Test void createsAcademicYear(){var r=new SchoolRequests.AcademicYearRequest("2026-27","Academic Year 2026-27",LocalDate.of(2026,4,1),LocalDate.of(2027,3,31),true);when(years.findByCode("2026-27")).thenReturn(Optional.empty());var y=new AcademicYear(r.code(),r.name(),r.startDate(),r.endDate(),r.active());when(years.save(any())).thenReturn(y);assertNotNull(service.createYear(r));verify(years).save(any(AcademicYear.class));}
 @Test void rejectsDuplicateGrade(){var g=new Grade("G1","Grade 1",1,true);when(grades.findByCode("G1")).thenReturn(Optional.of(g));var r=new SchoolRequests.GradeRequest("G1","Grade 1",1,true);assertThrows(SchoolExceptions.Duplicate.class,()->service.createGrade(r));verify(grades,never()).save(any());}
 @Test void createsFeeStructureWithItems(){var y=new AcademicYear("2026-27","AY",LocalDate.of(2026,4,1),LocalDate.of(2027,3,31),true);var g=new Grade("G1","Grade 1",1,true);var c=new FeeComponent("TUITION","Tuition",FeeFrequency.MONTHLY,true);when(years.findById(1L)).thenReturn(Optional.of(y));when(grades.findById(2L)).thenReturn(Optional.of(g));when(structures.findByAcademicYearIdAndGradeId(1L,2L)).thenReturn(Optional.empty());when(components.findById(3L)).thenReturn(Optional.of(c));when(structures.save(any(FeeStructure.class))).thenAnswer(invocation -> invocation.getArgument(0));var req=new SchoolRequests.FeeStructureRequest(1L,2L,"G1 Fees",true,List.of(new SchoolRequests.FeeItemRequest(3L,new BigDecimal("1000.00"),true)));var result=service.saveStructure(req);assertEquals(1,result.getItems().size());assertEquals(new BigDecimal("1000.00"),result.getItems().get(0).getAmount());}
 @Test void preventsDuplicateEnrollment(){when(enrollments.existsByStudentIdAndAcademicYearId(1L,2L)).thenReturn(true);var req=new SchoolRequests.EnrollmentRequest(1L,2L,3L,LocalDate.now());assertThrows(SchoolExceptions.Duplicate.class,()->service.enroll(req));verify(enrollments,never()).save(any());}
}
