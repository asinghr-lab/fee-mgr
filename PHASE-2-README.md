# School Fee Management - Phase 2

## Baseline
Phase 2 is built directly from `fee-mgr-v2-thymeleaf-layout-dialect-sidebar-fixed.zip` (Phase 1).

## Scope
The School module is introduced as a modular bounded context and exposes REST APIs plus Thymeleaf UI.

### School module
- AcademicYear
- Grade
- Student
- StudentEnrollment
- FeeComponent
- FeeStructure
- FeeStructureItem

Fee configuration is intentionally part of the School module, per the agreed design.

## Security
School UI and REST APIs require `ADMIN` or `STAFF`.

Seed users:
- `admin` / `admin123`
- `staff` / `staff123`

## UI
- `/school/academic-years`
- `/school/grades`
- `/school/students`
- `/school/students/new`
- `/school/enrollments`
- `/school/fee-components`
- `/school/fee-structures`

All authenticated pages use Thymeleaf Layout Dialect via `layout:decorate="~{fragments/layout}"`.

## REST API
Base URL: `/api/school`

### Academic Years
- `GET /academic-years`
- `POST /academic-years`
- `PUT /academic-years/{id}`

POST/PUT example:
```json
{
  "code": "2026-27",
  "name": "Academic Year 2026-27",
  "startDate": "2026-04-01",
  "endDate": "2027-03-31",
  "active": true
}
```

### Grades
- `GET /grades`
- `POST /grades`
- `PUT /grades/{id}`

```json
{
  "code": "G1",
  "name": "Grade 1",
  "displayOrder": 4,
  "active": true
}
```

### Fee Components
- `GET /fee-components`
- `POST /fee-components`
- `PUT /fee-components/{id}`

```json
{
  "code": "TUITION",
  "name": "Tuition Fee",
  "frequency": "MONTHLY",
  "active": true
}
```

Supported frequencies: `MONTHLY`, `QUARTERLY`, `HALF_YEARLY`, `ANNUAL`, `ONE_TIME`.

### Fee Structures
- `GET /fee-structures`
- `GET /fee-structures/{id}`
- `POST /fee-structures`
- `PUT /fee-structures/{id}`

```json
{
  "academicYearId": 1,
  "gradeId": 4,
  "name": "Grade 1 Standard Fee Structure",
  "active": true,
  "items": [
    {
      "componentId": 1,
      "amount": 2500.00,
      "discountAllowed": true
    },
    {
      "componentId": 2,
      "amount": 1000.00,
      "discountAllowed": false
    }
  ]
}
```

A grade can have only one fee structure for an academic year.

### Students
- `GET /students`
- `POST /students`
- `PUT /students/{id}`

```json
{
  "admissionNumber": "ADM-1001",
  "firstName": "Aarav",
  "lastName": "Rawat",
  "fatherName": "Rajesh Rawat",
  "motherName": "Sunita Rawat",
  "dateOfBirth": "2017-06-15",
  "gender": "MALE",
  "mobileNumber": "9876543210",
  "addressLine1": "Main Road",
  "addressLine2": "Near School",
  "city": "Kotdwar",
  "state": "Uttarakhand"
}
```

### Student Enrollment
- `GET /enrollments`
- `POST /enrollments`
- `POST /enrollments/{id}/withdraw`

```json
{
  "studentId": 1,
  "academicYearId": 1,
  "gradeId": 4,
  "enrollmentDate": "2026-04-01"
}
```

A student can have only one enrollment per academic year.

## Test suites
The phase contains:
- `SchoolApplicationServiceTest`
- `SchoolRestControllerSecurityTest`
- Existing Phase-1 Identity test suites

Tests cover duplicate constraints, fee structure creation, enrollment constraints and role-based access to School APIs.

## Running locally
```bash
./mvnw clean test
./mvnw spring-boot:run
```

Open `http://localhost:8080/login`.
