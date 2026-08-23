package com.discover.schoolfee.school.api;

import com.discover.schoolfee.school.application.SchoolApplicationService;
import com.discover.schoolfee.school.dto.PageResponse;
import com.discover.schoolfee.school.dto.SchoolListResponses.*;
import com.discover.schoolfee.school.dto.SchoolRequests.*;
import com.discover.schoolfee.school.dto.SchoolResponses;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/school")
public class SchoolRestController {
    private static final int PAGE_SIZE = 10;
    private final SchoolApplicationService s;

    public SchoolRestController(SchoolApplicationService s) {
        this.s = s;
    }

    @GetMapping("/academic-years")
    public PageResponse<AcademicYearListResponse> years(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.from(s.years(search, PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
    }

    @PostMapping("/academic-years")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.AcademicYearResponse createYear(@Valid @RequestBody AcademicYearRequest r) {
        return SchoolResponses.year(s.createYear(r));
    }

    @PutMapping("/academic-years/{id}")
    public SchoolResponses.AcademicYearResponse updateYear(
            @PathVariable long id, @Valid @RequestBody AcademicYearRequest r) {
        s.updateYear(id, r);
        return SchoolResponses.year(s.year(id));
    }

    @GetMapping("/grades")
    public PageResponse<GradeListResponse> grades(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.from(s.grades(search, PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
    }

    @PostMapping("/grades")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.GradeResponse createGrade(@Valid @RequestBody GradeRequest r) {
        var created = s.createGrade(r);
        return s.gradeResponse(created.getId());
    }

    @PutMapping("/grades/{id}")
    public SchoolResponses.GradeResponse updateGrade(
            @PathVariable long id, @Valid @RequestBody GradeRequest r) {
        s.updateGrade(id, r);
        return s.gradeResponse(id);
    }

    @PostMapping("/grades/{id}/fee-structure")
    @PreAuthorize("hasRole('ADMIN')")
    public SchoolResponses.GradeResponse link(
            @PathVariable long id, @Valid @RequestBody GradeFeeStructureLinkRequest r) {
        if (!idEquals(id, r.gradeId())) {
            throw new IllegalArgumentException("Path grade id and request grade id must match.");
        }
        s.linkFeeStructureVersion(r);
        return s.gradeResponse(id);
    }

    @GetMapping("/fee-components")
    public PageResponse<FeeComponentListResponse> components(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.from(s.components(search, PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
    }

    @PostMapping("/fee-components")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.FeeComponentResponse createComponent(@Valid @RequestBody FeeComponentRequest r) {
        return SchoolResponses.component(s.createComponent(r));
    }

    @PutMapping("/fee-components/{id}")
    public SchoolResponses.FeeComponentResponse updateComponent(
            @PathVariable long id, @Valid @RequestBody FeeComponentRequest r) {
        s.updateComponent(id, r);
        return SchoolResponses.component(s.component(id));
    }

    @GetMapping("/fee-structures")
    public PageResponse<FeeStructureListResponse> structures(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.from(s.structures(search, PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
    }

    @GetMapping("/fee-structures/{id}")
    public SchoolResponses.FeeStructureResponse structure(@PathVariable long id) {
        return s.structureResponse(id);
    }

    @PostMapping("/fee-structures")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.FeeStructureResponse createStructure(@Valid @RequestBody FeeStructureRequest r) {
        var created = s.createStructure(r);
        return s.structureResponse(created.getId());
    }

    @PostMapping("/fee-structures/{id}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.FeeStructureResponse createVersion(
            @PathVariable long id, @Valid @RequestBody FeeStructureRequest r) {
        s.createNewVersion(id, r);
        return s.structureResponse(id);
    }

    @PatchMapping("/fee-structures/{id}/description")
    public SchoolResponses.FeeStructureResponse updateDescription(
            @PathVariable long id, @RequestBody FeeStructureDescriptionRequest r) {
        if (r.structureId() != null && !idEquals(id, r.structureId())) {
            throw new IllegalArgumentException("Path structure id and request structure id must match.");
        }
        s.updateStructureDescription(id, r.description());
        return s.structureResponse(id);
    }

    @GetMapping("/students")
    public PageResponse<StudentListResponse> students(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.from(s.students(search, PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.StudentResponse createStudent(@Valid @RequestBody StudentRequest r) {
        return SchoolResponses.student(s.createStudent(r));
    }

    @PutMapping("/students/{id}")
    public SchoolResponses.StudentResponse updateStudent(
            @PathVariable long id, @Valid @RequestBody StudentRequest r) {
        s.updateStudent(id, r);
        return SchoolResponses.student(s.student(id));
    }

    @GetMapping("/enrollments")
    public PageResponse<EnrollmentListResponse> enrollments(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page) {
        return PageResponse.from(s.enrollments(search, PageRequest.of(Math.max(page, 0), PAGE_SIZE)));
    }

    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    public SchoolResponses.EnrollmentResponse enroll(@Valid @RequestBody EnrollmentRequest r) {
        return SchoolResponses.enrollment(s.enroll(r));
    }

    @PostMapping("/enrollments/{id}/withdraw")
    public SchoolResponses.EnrollmentResponse withdraw(@PathVariable long id) {
        s.withdrawEnrollment(id);
        return s.enrollmentResponse(id);
    }

    private boolean idEquals(Long left, Long right) {
        return right != null && left != null && left.equals(right);
    }
}
