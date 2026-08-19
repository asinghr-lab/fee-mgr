package com.discover.schoolfee.school.web;

import com.discover.schoolfee.school.api.*;
import com.discover.schoolfee.school.api.SchoolRequests.*;
import com.discover.schoolfee.school.application.SchoolApplicationService;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*;

@RestController
@RequestMapping("/api/school")
public class SchoolRestController {
 private final SchoolApplicationService s; public SchoolRestController(SchoolApplicationService s){this.s=s;}
 @GetMapping("/academic-years") public List<SchoolResponses.AcademicYearResponse> years(){return s.years().stream().map(SchoolResponses::year).toList();}
 @PostMapping("/academic-years") @ResponseStatus(HttpStatus.CREATED) public SchoolResponses.AcademicYearResponse createYear(@Valid @RequestBody AcademicYearRequest r){return SchoolResponses.year(s.createYear(r));}
 @PutMapping("/academic-years/{id}") public SchoolResponses.AcademicYearResponse updateYear(@PathVariable long id,@Valid @RequestBody AcademicYearRequest r){s.updateYear(id,r);return SchoolResponses.year(s.year(id));}
 @GetMapping("/grades") public List<SchoolResponses.GradeResponse> grades(){return s.grades().stream().map(SchoolResponses::grade).toList();}
 @PostMapping("/grades") @ResponseStatus(HttpStatus.CREATED) public SchoolResponses.GradeResponse createGrade(@Valid @RequestBody GradeRequest r){return SchoolResponses.grade(s.createGrade(r));}
 @PutMapping("/grades/{id}") public SchoolResponses.GradeResponse updateGrade(@PathVariable long id,@Valid @RequestBody GradeRequest r){s.updateGrade(id,r);return SchoolResponses.grade(s.grade(id));}
 @GetMapping("/fee-components") public List<SchoolResponses.FeeComponentResponse> components(){return s.components().stream().map(SchoolResponses::component).toList();}
 @PostMapping("/fee-components") @ResponseStatus(HttpStatus.CREATED) public SchoolResponses.FeeComponentResponse createComponent(@Valid @RequestBody FeeComponentRequest r){return SchoolResponses.component(s.createComponent(r));}
 @PutMapping("/fee-components/{id}") public SchoolResponses.FeeComponentResponse updateComponent(@PathVariable long id,@Valid @RequestBody FeeComponentRequest r){s.updateComponent(id,r);return SchoolResponses.component(s.component(id));}
 @GetMapping("/fee-structures") public List<SchoolResponses.FeeStructureResponse> structures(){return s.structures().stream().map(SchoolResponses::structure).toList();}
 @GetMapping("/fee-structures/{id}") public SchoolResponses.FeeStructureResponse structure(@PathVariable long id){return SchoolResponses.structure(s.structure(id));}
 @PostMapping("/fee-structures") @ResponseStatus(HttpStatus.CREATED) public SchoolResponses.FeeStructureResponse createStructure(@Valid @RequestBody FeeStructureRequest r){return SchoolResponses.structure(s.saveStructure(r));}
 @PutMapping("/fee-structures/{id}") public SchoolResponses.FeeStructureResponse updateStructure(@PathVariable long id,@Valid @RequestBody FeeStructureRequest r){s.updateStructure(id,r);return SchoolResponses.structure(s.structure(id));}
 @GetMapping("/students") public List<SchoolResponses.StudentResponse> students(){return s.students().stream().map(SchoolResponses::student).toList();}
 @PostMapping("/students") @ResponseStatus(HttpStatus.CREATED) public SchoolResponses.StudentResponse createStudent(@Valid @RequestBody StudentRequest r){return SchoolResponses.student(s.createStudent(r));}
 @PutMapping("/students/{id}") public SchoolResponses.StudentResponse updateStudent(@PathVariable long id,@Valid @RequestBody StudentRequest r){s.updateStudent(id,r);return SchoolResponses.student(s.student(id));}
 @GetMapping("/enrollments") public List<SchoolResponses.EnrollmentResponse> enrollments(){return s.enrollments().stream().map(SchoolResponses::enrollment).toList();}
 @PostMapping("/enrollments") @ResponseStatus(HttpStatus.CREATED) public SchoolResponses.EnrollmentResponse enroll(@Valid @RequestBody EnrollmentRequest r){return SchoolResponses.enrollment(s.enroll(r));}
 @PostMapping("/enrollments/{id}/withdraw") public SchoolResponses.EnrollmentResponse withdraw(@PathVariable long id){s.withdrawEnrollment(id);return SchoolResponses.enrollment(s.enrollment(id));}
}
