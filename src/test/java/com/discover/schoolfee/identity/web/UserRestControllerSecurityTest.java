package com.discover.schoolfee.identity.web;

import com.discover.schoolfee.identity.api.UserRestController;
import com.discover.schoolfee.identity.application.UserApplicationService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserRestController.class)
@Import(com.discover.schoolfee.identity.infrastructure.SecurityConfig.class)
public class UserRestControllerSecurityTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserApplicationService userApplicationService;

    @Test
    void anonymousUserCannotAccessUsers() throws Exception {

        mockMvc.perform(
                get("/api/identity/users"))
                .andExpect(
                        status().isUnauthorized());
    }

    @Test
    @WithMockUser(
            username = "staff",
            roles = "STAFF")
    void staffCannotAccessUserAdministration()
            throws Exception {

        mockMvc.perform(
                get("/api/identity/users"))
                .andExpect(
                        status().isForbidden());
    }

    @Test
    @WithMockUser(
            username = "admin",
            roles = "ADMIN")
    void adminCanAccessUserAdministration()
            throws Exception {

        mockMvc.perform(
                get("/api/identity/users"))
                .andExpect(
                        status().isOk());
    }
}