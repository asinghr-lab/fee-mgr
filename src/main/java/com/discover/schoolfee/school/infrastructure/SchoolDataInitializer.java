package com.discover.schoolfee.school.infrastructure;

import com.discover.schoolfee.school.domain.*;
import com.discover.schoolfee.school.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class SchoolDataInitializer {

    @Bean
    CommandLineRunner initializeSchool(
            AcademicYearRepository academicYearRepository,
            GradeRepository gradeRepository,
            StudentRepository studentRepository,
            StudentEnrollmentRepository enrollmentRepository,
            FeeComponentRepository feeComponentRepository,
            FeeStructureRepository feeStructureRepository,
            FeeStructureVersionRepository versionRepository,
            FeeStructureItemRepository itemRepository) {

        return args -> initialize(
                academicYearRepository,
                gradeRepository,
                studentRepository,
                enrollmentRepository,
                feeComponentRepository,
                feeStructureRepository,
                versionRepository,
                itemRepository);
    }

    @Transactional
    protected void initialize(
            AcademicYearRepository academicYearRepository,
            GradeRepository gradeRepository,
            StudentRepository studentRepository,
            StudentEnrollmentRepository enrollmentRepository,
            FeeComponentRepository feeComponentRepository,
            FeeStructureRepository feeStructureRepository,
            FeeStructureVersionRepository versionRepository,
            FeeStructureItemRepository itemRepository) {

        AcademicYear academicYear = academicYearRepository.findByCode("2026-27")
                .orElseGet(() -> academicYearRepository.save(
                        new AcademicYear(
                                "2026-27",
                                "Academic Year 2026-27",
                                LocalDate.of(2026, 4, 1),
                                LocalDate.of(2027, 3, 31),
                                true)));

        List<Grade> grades = initializeGrades(gradeRepository);

        List<FeeComponentSeed> componentSeeds = List.of(
                new FeeComponentSeed("ADMISSION", "Admission Fee", "One-time admission fee",
                        FeeFrequency.ONE_TIME, new BigDecimal("10000.00")),
                new FeeComponentSeed("ANNUAL", "Annual Fee", "Annual fee",
                        FeeFrequency.ANNUAL, new BigDecimal("12000.00")),
                new FeeComponentSeed("DEVELOPMENT", "Development Fee", "Half-yearly development fee",
                        FeeFrequency.HALF_YEARLY, new BigDecimal("5000.00")),
                new FeeComponentSeed("BUILDING", "Building Fee", "Half-yearly building fee",
                        FeeFrequency.HALF_YEARLY, new BigDecimal("4000.00")),
                new FeeComponentSeed("TRIP", "Trip Fee", "Quarterly trip fee",
                        FeeFrequency.QUARTERLY, new BigDecimal("1500.00")),
                new FeeComponentSeed("LIBRARY", "Library Fee", "Quarterly library fee",
                        FeeFrequency.QUARTERLY, new BigDecimal("300.00")),
                new FeeComponentSeed("TUITION", "Tuition Fee", "Monthly tuition fee",
                        FeeFrequency.MONTHLY, new BigDecimal("3000.00")),
                new FeeComponentSeed("COMPUTER", "Computer Fee", "Monthly computer fee",
                        FeeFrequency.MONTHLY, new BigDecimal("200.00")),
                new FeeComponentSeed("TRANSPORT", "Transport Fee", "Monthly transport fee",
                        FeeFrequency.MONTHLY, new BigDecimal("1000.00"))
        );

        List<FeeComponent> components = new ArrayList<>();
        for (FeeComponentSeed seed : componentSeeds) {
            components.add(feeComponentRepository.findByCode(seed.code())
                    .orElseGet(() -> feeComponentRepository.save(
                            new FeeComponent(
                                    seed.code(),
                                    seed.name(),
                                    seed.description(),
                                    true))));
        }

        FeeStructure standard = feeStructureRepository.findByCode("STANDARD")
                .orElseGet(() -> feeStructureRepository.save(
                        new FeeStructure(
                                "STANDARD",
                                "Standard Fee Structure",
                                "Standard fee structure containing all applicable fee components")));

        FeeStructureVersion standardVersion =
                versionRepository.findTopByFeeStructureIdOrderByVersionNumberDesc(standard.getId())
                        .orElseGet(() -> createStandardVersion(
                                standard,
                                components,
                                componentSeeds,
                                versionRepository,
                                itemRepository));

        // Ensure every grade uses exactly the selected STANDARD version.
        grades.forEach(grade -> {
            if (grade.getFeeStructureVersion() == null
                    || !standardVersion.getId().equals(grade.getFeeStructureVersion().getId())) {
                grade.linkFeeStructureVersion(standardVersion);
                gradeRepository.save(grade);
            }
        });

        initializeStudentsAndEnrollments(
                academicYear,
                grades,
                studentRepository,
                enrollmentRepository);
    }

    private List<Grade> initializeGrades(GradeRepository gradeRepository) {
        List<Grade> result = new ArrayList<>();

        for (int number = 1; number <= 12; number++) {
            String code = "GRADE" + number;
            String name = "Grade" + number;
            int studNumber=number;
            Grade grade = gradeRepository.findByCode(code)
                    .orElseGet(() -> gradeRepository.save(
                            new Grade(
                                    code,
                                    name,
                                    studNumber,
                                    "A",
                                    true)));

            result.add(grade);
        }

        return result;
    }

    private FeeStructureVersion createStandardVersion(
            FeeStructure structure,
            List<FeeComponent> components,
            List<FeeComponentSeed> seeds,
            FeeStructureVersionRepository versionRepository,
            FeeStructureItemRepository itemRepository) {

        FeeStructureVersion version = versionRepository.save(
                new FeeStructureVersion(
                        1,
                        "Standard Fee Structure",
                        structure));

        for (int index = 0; index < components.size(); index++) {
            FeeComponent component = components.get(index);
            FeeComponentSeed seed = seeds.get(index);

            itemRepository.save(
                    new FeeStructureItem(
                            version,
                            component,
                            seed.amount(),
                            seed.frequency(),
                            index + 1));
        }

        return version;
    }

    private void initializeStudentsAndEnrollments(
            AcademicYear academicYear,
            List<Grade> grades,
            StudentRepository studentRepository,
            StudentEnrollmentRepository enrollmentRepository) {

        for (int gradeIndex = 0; gradeIndex < grades.size(); gradeIndex++) {
            Grade grade = grades.get(gradeIndex);

            for (int studentIndex = 1; studentIndex <= 3; studentIndex++) {
                int sequence = gradeIndex * 3 + studentIndex;

                String admissionNumber = String.format(
                        "ADM-G%02d-%03d",
                        gradeIndex + 1,
                        studentIndex);

                Student student = studentRepository
                        .findByAdmissionNumber(admissionNumber)
                        .orElseGet(() -> studentRepository.save(
                                new Student(
                                        admissionNumber,
                                        "Student",
                                        String.format("%02d", sequence),
                                        "Father " + String.format("%02d", sequence),
                                        "Mother " + String.format("%02d", sequence),
                                        LocalDate.of(2012, 1, 1).plusDays(sequence),
                                        sequence % 2 == 0 ? "FEMALE" : "MALE",
                                        String.format("900000%04d", sequence),
                                        "House " + sequence,
                                        "School Road",
                                        "City",
                                        "State")));

                if (!enrollmentRepository.existsByStudentIdAndAcademicYearId(
                        student.getId(),
                        academicYear.getId())) {

                    enrollmentRepository.save(
                            new StudentEnrollment(
                                    student,
                                    academicYear,
                                    grade,
                                    LocalDate.of(2026, 4, 1)));
                }
            }
        }
    }

    private record FeeComponentSeed(
            String code,
            String name,
            String description,
            FeeFrequency frequency,
            BigDecimal amount) {
    }
}
