package br.com.gabrielmartins.gestao_vagas.modules.company.controllers;

import br.com.gabrielmartins.gestao_vagas.exceptions.CompanyNotFoundException;
import br.com.gabrielmartins.gestao_vagas.modules.company.dto.CreateJobDTO;
import br.com.gabrielmartins.gestao_vagas.modules.company.entities.CompanyEntity;
import br.com.gabrielmartins.gestao_vagas.modules.company.repositories.CompanyRepository;
import br.com.gabrielmartins.gestao_vagas.utils.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CreateJobControllerTest {

    private MockMvc mvc;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private WebApplicationContext context;

    @BeforeEach
    public void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

    }

    @Test
    public void should_be_able_to_create_a_new_job() throws Exception {

        var createdCompany= CompanyEntity.builder()
                .description("Company test description")
                .email("company@test.com")
                .password("1234567890")
                .username("company_test")
                .name("Company Test")
                .build();

        createdCompany = companyRepository.saveAndFlush(createdCompany);

        var createdJob = CreateJobDTO.builder().benefits("Benefits test").description("Test description").level("JUNIOR").build();

        mvc.perform(
                MockMvcRequestBuilders.post("/company/jobs/")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestUtils.objectToJson(createdJob))
                        .header("Authorization" , TestUtils.generateToken(createdCompany.getId() , "JAVAGAS_@123#")))
                        .andExpect(MockMvcResultMatchers.status().isOk());

    }

    @Test
    public void should_not_be_able_to_create_a_new_job_if_company_not_found() throws Exception {
        var createdCompany= CompanyEntity.builder()
                .description("Company test description")
                .email("company@test.com")
                .password("1234567890")
                .username("company_test")
                .name("Company Test")
                .build();

        var createdJob = CreateJobDTO.builder().benefits("Benefits test").description("Test description").level("JUNIOR").build();

            mvc.perform(
                    MockMvcRequestBuilders.post("/company/jobs/")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(TestUtils.objectToJson(createdJob))
                            .header("Authorization" , TestUtils.generateToken(UUID.randomUUID(), "JAVAGAS_@123#")))
                            .andExpect(MockMvcResultMatchers.status().isBadRequest());

    }



}
