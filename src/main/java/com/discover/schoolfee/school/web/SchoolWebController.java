package com.discover.schoolfee.school.web;

import com.discover.schoolfee.school.application.SchoolApplicationService;
import com.discover.schoolfee.school.domain.FeeFrequency;
import com.discover.schoolfee.school.dto.SchoolListResponses.*;
import com.discover.schoolfee.school.dto.SchoolRequests;
import com.discover.schoolfee.school.dto.SchoolResponses;
import com.discover.schoolfee.school.dto.SchoolWebForms.*;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;

@Controller
@RequestMapping("/ui/school")
public class SchoolWebController {
    private static final int PAGE_SIZE = 10;

    private final SchoolApplicationService s;

    public SchoolWebController(SchoolApplicationService s) {
        this.s = s;
    }

    @GetMapping
    public String home() {
        return "redirect:/ui/school/grades";
    }

    @GetMapping("/academic-years")
    public String years(@RequestParam(defaultValue = "") String search,
                        @RequestParam(defaultValue = "0") int page, Model m) {
        var result = s.years(search, PageRequest.of(safePage(page), PAGE_SIZE));
        m.addAttribute("years", result);
        m.addAttribute("search", search);
        m.addAttribute("form", new AcademicYearForm());
        return "school/academic-years";
    }

    @PostMapping("/academic-years")
    public String createYear(@Valid @ModelAttribute("form") AcademicYearForm f,
                             BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("years", s.years("", PageRequest.of(0, PAGE_SIZE)));
            m.addAttribute("search", "");
            return "school/academic-years";
        }
        try {
            s.createYear(f.toRequest());
            ra.addFlashAttribute("success", "Academic year created successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/academic-years";
    }

    @GetMapping("/grades")
    public String grades(@RequestParam(defaultValue = "") String search,
                         @RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("grades", s.grades(search, PageRequest.of(safePage(page), PAGE_SIZE)));
        m.addAttribute("search", search);
        m.addAttribute("form", new GradeForm());
        return "school/grades";
    }

    @PostMapping("/grades")
    public String createGrade(@Valid @ModelAttribute("form") GradeForm f,
                              BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("grades", s.grades("", PageRequest.of(0, PAGE_SIZE)));
            m.addAttribute("search", "");
            return "school/grades";
        }
        try {
            s.createGrade(f.toRequest());
            ra.addFlashAttribute("success", "Grade created successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/grades";
    }

    @GetMapping("/fee-components")
    public String components(@RequestParam(defaultValue = "") String search,
                             @RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("components", s.components(search, PageRequest.of(safePage(page), PAGE_SIZE)));
        m.addAttribute("search", search);
        m.addAttribute("form", new FeeComponentForm());
        return "school/fee-components";
    }

    @PostMapping("/fee-components")
    public String createComponent(@Valid @ModelAttribute("form") FeeComponentForm f,
                                  BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) {
            m.addAttribute("components", s.components("", PageRequest.of(0, PAGE_SIZE)));
            m.addAttribute("search", "");
            return "school/fee-components";
        }
        try {
            s.createComponent(f.toRequest());
            ra.addFlashAttribute("success", "Fee component created successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/fee-components";
    }

    @GetMapping("/fee-structures")
    public String structures(@RequestParam(defaultValue = "") String search,
                             @RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("structures", s.structures(search, PageRequest.of(safePage(page), PAGE_SIZE)));
        m.addAttribute("search", search);
        m.addAttribute("components", s.activeComponents());
        m.addAttribute("frequencies", FeeFrequency.values());
        m.addAttribute("form", newStructureForm());
        return "school/fee-structures";
    }

    @PostMapping("/fee-structures")
    public String createStructure(@ModelAttribute("form") FeeStructureForm f,
                                  RedirectAttributes ra) {
        try {
            s.createStructure(f.toRequest());
            ra.addFlashAttribute("success", "Fee structure version 1 created successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/fee-structures";
    }

    @GetMapping("/fee-structures/{id}")
    public String structure(@PathVariable long id, Model m) {
        SchoolResponses.FeeStructureResponse structure = s.structureResponse(id);
        m.addAttribute("structure", structure);
        m.addAttribute("components", s.activeComponents());
        m.addAttribute("frequencies", FeeFrequency.values());
        m.addAttribute("form", formFromStructure(structure));
        return "school/fee-structure-detail";
    }

    @PostMapping("/fee-structures/{id}/versions")
    public String newVersion(@PathVariable long id,
                             @ModelAttribute("form") FeeStructureForm f,
                             RedirectAttributes ra) {
        try {
            s.createNewVersion(id, f.toRequest());
            ra.addFlashAttribute("success", "New immutable fee structure version created.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/fee-structures/" + id;
    }

    @GetMapping("/grade-fee-structures")
    public String gradeFeeStructures(@RequestParam(defaultValue = "") String search,
                                     @RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("grades", s.grades(search, PageRequest.of(safePage(page), PAGE_SIZE)));
        m.addAttribute("search", search);
        m.addAttribute("structureOptions", s.feeStructureVersionOptions());
        m.addAttribute("form", new GradeFeeStructureLinkForm());
        return "school/grade-fee-structures";
    }

    @PostMapping("/grade-fee-structures/link")
    @PreAuthorize("hasRole('ADMIN')")
    public String link(@ModelAttribute GradeFeeStructureLinkForm f, RedirectAttributes ra) {
        try {
            s.linkFeeStructureVersion(new SchoolRequests.GradeFeeStructureLinkRequest(
                    f.getGradeId(), f.getFeeStructureVersionId()));
            ra.addFlashAttribute("success", "Fee structure version linked to grade.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/grade-fee-structures";
    }

    @GetMapping("/students")
    public String students(@RequestParam(defaultValue = "") String search,
                           @RequestParam(required = false) Long gradeId,
                           @RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("students", s.students(search, gradeId, PageRequest.of(safePage(page), PAGE_SIZE)));
        m.addAttribute("search", search);
        m.addAttribute("gradeId", gradeId);
        m.addAttribute("grades", s.grades("", PageRequest.of(0, 100)).getContent());
        return "school/students";
    }

    @GetMapping("/students/new")
    public String newStudent(Model m) {
        m.addAttribute("form", new StudentForm());
        return "school/student-form";
    }

    @PostMapping("/students")
    public String createStudent(@Valid @ModelAttribute("form") StudentForm f,
                                BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) return "school/student-form";
        try {
            s.createStudent(f.toRequest());
            ra.addFlashAttribute("success", "Student added successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/students";
    }

    @GetMapping("/enrollments")
    public String enrollments(@RequestParam(defaultValue = "") String search,
                              @RequestParam(defaultValue = "0") int page, Model m) {
        m.addAttribute("enrollments", s.enrollments(search, PageRequest.of(safePage(page), PAGE_SIZE)));
        m.addAttribute("search", search);
        // These are form-selection data, not a list-page entity graph.
        m.addAttribute("students", s.students("", PageRequest.of(0, 100)).getContent());
        m.addAttribute("years", s.years("", PageRequest.of(0, 100)).getContent());
        m.addAttribute("grades", s.grades("", PageRequest.of(0, 100)).getContent());
        m.addAttribute("form", new EnrollmentForm());
        return "school/enrollments";
    }

    @PostMapping("/enrollments")
    public String enroll(@ModelAttribute("form") EnrollmentForm f, RedirectAttributes ra) {
        try {
            s.enroll(f.toRequest());
            ra.addFlashAttribute("success", "Student enrolled successfully.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/enrollments";
    }

    @PostMapping("/enrollments/{id}/withdraw")
    public String withdraw(@PathVariable long id, RedirectAttributes ra) {
        try {
            s.withdrawEnrollment(id);
            ra.addFlashAttribute("success", "Enrollment withdrawn.");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ui/school/enrollments";
    }

    private FeeStructureForm newStructureForm() {
        var f = new FeeStructureForm();
        f.getItems().add(new FeeStructureItemForm());
        return f;
    }

    private FeeStructureForm formFromStructure(SchoolResponses.FeeStructureResponse structure) {
        var f = new FeeStructureForm();
        f.setId(structure.id());
        f.setCode(structure.code());
        f.setName(structure.name());
        f.setDescription(structure.description());
        if (!structure.versions().isEmpty()) {
            var latest = structure.versions().get(0);
            latest.items().forEach(i -> f.getItems().add(
                    new FeeStructureItemForm(i.componentId(), i.amount(), i.frequency())));
        }
        if (f.getItems().isEmpty()) f.getItems().add(new FeeStructureItemForm());
        return f;
    }

    private int safePage(int page) {
        return Math.max(page, 0);
    }
}
