package org.pvtg10.pvtg10;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;


import org.pvtg10.pvtg10.Controllers.SignUpController;
import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Services.SignUpService;

@WebMvcTest(SignUpController.class)
public class SignUpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SignUpService signUpService;

    @Test
    @WithMockUser
    public void testShowAddForm() throws Exception {
        mockMvc.perform(get("/signup/company"))
                .andExpect(status().isOk())
                .andExpect(view().name("add-company"))
                .andExpect(model().attributeExists("company")); 
    }

    @Test
    @WithMockUser(roles = "USER") 
    public void testAddCompany() throws Exception {
        Company company = new Company();
        doNothing().when(signUpService).registerCompany(any(Company.class)); 

        mockMvc.perform(post("/signup/company")
                .flashAttr("company", company)
                .with(csrf())) 
                .andExpect(status().isOk())
                .andExpect(view().name("add-company"))
                .andExpect(model().attributeExists("successMessage"));

        verify(signUpService, times(1)).registerCompany(any(Company.class));
    }
}
