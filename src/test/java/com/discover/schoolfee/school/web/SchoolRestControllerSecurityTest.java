package com.discover.schoolfee.school.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
class SchoolRestControllerSecurityTest {
 @Autowired MockMvc mvc;
 @Test @WithMockUser(roles="STAFF") void staffCanReadSchoolApi() throws Exception {mvc.perform(get("/api/school/grades")).andExpect(status().isOk());}
 @Test @WithMockUser(roles="ADMIN") void adminCanReadSchoolApi() throws Exception {mvc.perform(get("/api/school/academic-years")).andExpect(status().isOk());}
 @Test void anonymousCannotReadSchoolApi() throws Exception {mvc.perform(get("/api/school/students")).andExpect(status().isUnauthorized());}
}
