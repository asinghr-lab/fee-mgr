package com.discover.schoolfee.school.infrastructure;

import com.discover.schoolfee.school.domain.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;

@Configuration
public class SchoolDataInitializer {
 @Bean CommandLineRunner initializeSchool(AcademicYearRepository years,GradeRepository grades,FeeComponentRepository components){return args->{
   AcademicYear y=years.findByCode("2026-27").orElseGet(()->years.save(new AcademicYear("2026-27","Academic Year 2026-27",LocalDate.of(2026,4,1),LocalDate.of(2027,3,31),true)));
   if(grades.count()==0){grades.save(new Grade("NUR","Nursery",1,true));grades.save(new Grade("LKG","LKG",2,true));grades.save(new Grade("UKG","UKG",3,true));grades.save(new Grade("G1","Grade 1",4,true));}
   if(components.count()==0){components.save(new FeeComponent("TUITION","Tuition Fee",FeeFrequency.MONTHLY,true));components.save(new FeeComponent("TRANSPORT","Transport Fee",FeeFrequency.MONTHLY,true));components.save(new FeeComponent("ANNUAL","Annual Charges",FeeFrequency.ANNUAL,true));}
 };
 }
}
