package com.discover.schoolfee.school.application;

import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.dto.SchoolListResponses.*;
import com.discover.schoolfee.school.dto.SchoolRequests.*;
import com.discover.schoolfee.school.dto.SchoolResponses;
import com.discover.schoolfee.school.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class SchoolApplicationService {
    private final AcademicYearRepository years;
    private final GradeRepository grades;
    private final FeeComponentRepository components;
    private final FeeStructureRepository structures;
    private final FeeStructureVersionRepository versions;
    private final FeeStructureItemRepository structureItems;
    private final StudentRepository students;
    private final StudentEnrollmentRepository enrollments;

    public SchoolApplicationService(
            AcademicYearRepository years,
            GradeRepository grades,
            FeeComponentRepository components,
            FeeStructureRepository structures,
            FeeStructureVersionRepository versions,
            FeeStructureItemRepository structureItems,
            StudentRepository students,
            StudentEnrollmentRepository enrollments) {
        this.years = years;
        this.grades = grades;
        this.components = components;
        this.structures = structures;
        this.versions = versions;
        this.structureItems = structureItems;
        this.students = students;
        this.enrollments = enrollments;
    }

    public Page<AcademicYearListResponse> years(String search, Pageable pageable) {
        return years.search(normalize(search), pageable);
    }

    public AcademicYear createYear(AcademicYearRequest r) {
        if (years.findByCode(r.code()).isPresent()) {
            throw new SchoolExceptions.Duplicate("Academic year code already exists: " + r.code());
        }
        if (!r.endDate().isAfter(r.startDate())) {
            throw new IllegalArgumentException("Academic year end date must be after start date.");
        }
        return years.save(new AcademicYear(r.code(), r.name(), r.startDate(), r.endDate(), r.active()));
    }

    public AcademicYear year(long id) {
        return years.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Academic year not found: " + id));
    }

    public void updateYear(long id, AcademicYearRequest r) {
        AcademicYear y = year(id);
        years.findByCode(r.code())
                .filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new SchoolExceptions.Duplicate("Academic year code already exists: " + r.code()); });
        if (!r.endDate().isAfter(r.startDate())) {
            throw new IllegalArgumentException("Academic year end date must be after start date.");
        }
        y.update(r.code(), r.name(), r.startDate(), r.endDate(), r.active());
    }

    public Page<GradeListResponse> grades(String search, Pageable pageable) {
        return grades.search(normalize(search), pageable);
    }

    public Grade createGrade(GradeRequest r) {
        if (grades.findByCode(r.code()).isPresent()) {
            throw new SchoolExceptions.Duplicate("Grade code already exists: " + r.code());
        }
        return grades.save(new Grade(r.code(), r.name(), r.displayOrder(), r.section(), r.active()));
    }

    public Grade grade(long id) {
        return grades.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Grade not found: " + id));
    }

    @Transactional(readOnly = true)
    public com.discover.schoolfee.school.dto.SchoolResponses.GradeResponse gradeResponse(long id) {
        return com.discover.schoolfee.school.dto.SchoolResponses.grade(grade(id));
    }

    public void updateGrade(long id, GradeRequest r) {
        Grade g = grade(id);
        grades.findByCode(r.code())
                .filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new SchoolExceptions.Duplicate("Grade code already exists: " + r.code()); });
        g.update(r.code(), r.name(), r.displayOrder(), r.section(), r.active());
    }

    public void linkFeeStructureVersion(GradeFeeStructureLinkRequest r) {
        Grade g = grade(r.gradeId());
        FeeStructureVersion v = version(r.feeStructureVersionId());
        g.linkFeeStructureVersion(v);
    }

    public Page<FeeComponentListResponse> components(String search, Pageable pageable) {
        return components.search(normalize(search), pageable);
    }

    public List<FeeComponent> activeComponents() {
        return components.findByActiveTrueOrderByNameAsc();
    }

    public FeeComponent createComponent(FeeComponentRequest r) {
        if (components.findByCode(r.code()).isPresent()) {
            throw new SchoolExceptions.Duplicate("Fee component code already exists: " + r.code());
        }
        return components.save(new FeeComponent(r.code(), r.name(), r.description(), r.active()));
    }

    public FeeComponent component(long id) {
        return components.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Fee component not found: " + id));
    }

    public void updateComponent(long id, FeeComponentRequest r) {
        FeeComponent c = component(id);
        if (!c.getCode().equals(r.code()) || !c.getName().equals(r.name())) {
            throw new IllegalArgumentException(
                    "Fee component code and name are immutable. Create a new component when either must change.");
        }
        c.updateDetails(r.description(), r.active());
    }

    public Page<FeeStructureListResponse> structures(String search, Pageable pageable) {
        return structures.search(normalize(search), pageable);
    }

    public FeeStructure structure(long id) {
        return structures.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Fee structure not found: " + id));
    }

    public FeeStructureVersion version(long id) {
        return versions.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Fee structure version not found: " + id));
    }

    public List<FeeStructureVersionOption> feeStructureVersionOptions() {
        return versions.findAllOptions();
    }

    @Transactional(readOnly = true)
    public SchoolResponses.FeeStructureResponse structureResponse(long id) {
        FeeStructure s = structure(id);
        List<FeeStructureVersionListResponse> versionRows = versions.findVersionResponses(id);
        List<Long> versionIds = versionRows.stream().map(FeeStructureVersionListResponse::id).toList();
        List<FeeItemListResponse> itemRows = versionIds.isEmpty()
                ? List.of()
                : structureItems.findItemResponsesForVersions(versionIds);

        Map<Long, List<FeeItemListResponse>> itemsByVersion = new HashMap<>();
        for (FeeItemListResponse item : itemRows) {
            itemsByVersion.computeIfAbsent(item.versionId(), k -> new ArrayList<>()).add(item);
        }

        List<SchoolResponses.FeeStructureVersionResponse> versionResponses = versionRows.stream()
                .map(v -> new SchoolResponses.FeeStructureVersionResponse(
                        v.id(), v.versionNumber(), v.structureName(), v.createdAt(), v.createdBy(), v.modifiedAt(),
                        itemsByVersion.getOrDefault(v.id(), List.of()).stream()
                                .map(i -> new SchoolResponses.FeeItemResponse(
                                        i.id(), i.componentId(), i.componentCode(), i.componentName(),
                                        i.amount(), i.frequency(), i.displayOrder()))
                                .toList()))
                .toList();

        return new SchoolResponses.FeeStructureResponse(
                s.getId(), s.getCode(), s.getName(), s.getDescription(), versionResponses);
    }

    /** Creates the structure master and immutable version 1. */
    public FeeStructure createStructure(FeeStructureRequest r) {
        if (structures.findByCode(r.code()).isPresent()) {
            throw new SchoolExceptions.Duplicate("Fee structure code already exists: " + r.code());
        }
        FeeStructure s = new FeeStructure(r.code(), r.name(), r.description());
        structures.save(s);
        FeeStructureVersion v = new FeeStructureVersion(1, r.name(), s);
       
        addItems(v, r.items());
        versions.save(v);
        return s;
    }

    /**
     * Any change other than description creates a new immutable version.
     * The structure name is therefore snapshotted on every version.
     */
    public FeeStructureVersion createNewVersion(long structureId, FeeStructureRequest r) {
        FeeStructure s = structure(structureId);
        if (!s.getCode().equals(r.code())) {
            throw new IllegalArgumentException("Fee structure code is immutable.");
        }

        int nextVersion = versions.findTopByFeeStructureIdOrderByVersionNumberDesc(structureId)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        s.updateName(r.name());
        s.updateDescription(r.description());

        FeeStructureVersion v = versions.save(new FeeStructureVersion(nextVersion, r.name(), s));
        addItems(v, r.items());
        return v;
    }

    /** Description is the only mutable master-level property. */
    public void updateStructureDescription(long structureId, String description) {
        structure(structureId).updateDescription(description);
    }

    private void addItems(FeeStructureVersion version, List<FeeItemRequest> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("At least one fee component is required.");
        }
        Set<Long> seen = new HashSet<>();
        for (int index = 0; index < items.size(); index++) {
            FeeItemRequest request = items.get(index);
            if (request.amount() == null || request.frequency() == null) {
                throw new IllegalArgumentException("Each selected fee component requires an amount and frequency.");
            }
            if (!seen.add(request.componentId())) {
                throw new SchoolExceptions.Duplicate("Duplicate fee component in structure.");
            }
            FeeComponent component = component(request.componentId());
            if (!component.isActive()) {
                throw new IllegalArgumentException("Inactive fee components cannot be added to a fee structure.");
            }
            if (request.amount().signum() < 0) {
                throw new IllegalArgumentException("Fee amount cannot be negative.");
            }
            structureItems.save(new FeeStructureItem(version, component, request.amount(), request.frequency(), index + 1));
        }
    }

    public Page<StudentListResponse> students(String search, Pageable pageable) {
        return students.search(normalize(search), null, pageable);
    }

    public Page<StudentListResponse> students(String search, Long gradeId, Pageable pageable) {
        return students.search(normalize(search), gradeId, pageable);
    }

    public Student student(long id) {
        return students.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Student not found: " + id));
    }

    public Student createStudent(StudentRequest r) {
        if (students.findByAdmissionNumber(r.admissionNumber()).isPresent()) {
            throw new SchoolExceptions.Duplicate("Admission number already exists: " + r.admissionNumber());
        }
        return students.save(new Student(r.admissionNumber(), r.firstName(), r.lastName(), r.fatherName(),
                r.motherName(), r.dateOfBirth(), r.gender(), r.mobileNumber(), r.addressLine1(),
                r.addressLine2(), r.city(), r.state()));
    }

    public void updateStudent(long id, StudentRequest r) {
        Student s = student(id);
        students.findByAdmissionNumber(r.admissionNumber())
                .filter(x -> !x.getId().equals(id))
                .ifPresent(x -> { throw new SchoolExceptions.Duplicate("Admission number already exists: " + r.admissionNumber()); });
        s.update(r.admissionNumber(), r.firstName(), r.lastName(), r.fatherName(), r.motherName(),
                r.dateOfBirth(), r.gender(), r.mobileNumber(), r.addressLine1(), r.addressLine2(), r.city(), r.state());
    }

    public Page<EnrollmentListResponse> enrollments(String search, Pageable pageable) {
        return enrollments.search(normalize(search), pageable);
    }

    public StudentEnrollment enroll(EnrollmentRequest r) {
        if (enrollments.existsByStudentIdAndAcademicYearId(r.studentId(), r.academicYearId())) {
            throw new SchoolExceptions.Duplicate("Student is already enrolled for this academic year");
        }
        return enrollments.save(new StudentEnrollment(student(r.studentId()), year(r.academicYearId()),
                grade(r.gradeId()), r.enrollmentDate()));
    }

    public StudentEnrollment enrollment(long id) {
        return enrollments.findById(id)
                .orElseThrow(() -> new SchoolExceptions.NotFound("Enrollment not found: " + id));
    }

    @Transactional(readOnly = true)
    public com.discover.schoolfee.school.dto.SchoolResponses.EnrollmentResponse enrollmentResponse(long id) {
        return com.discover.schoolfee.school.dto.SchoolResponses.enrollment(enrollment(id));
    }

    public void withdrawEnrollment(long id) {
        enrollment(id).withdraw();
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
