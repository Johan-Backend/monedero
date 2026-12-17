package com.johan.monedero.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.github.dockerjava.zerodep.shaded.org.apache.hc.core5.http.HttpStatus;
import com.johan.monedero.config.SecurityConfig;
import com.johan.monedero.user.EmailAlreadyRegisteredException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
public class AuthControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    @MockitoBean
    AuthService authService;

    @Test
    void save_validData_return201() throws Exception{
        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "email": "pedro@y.com",
                            "password": "Secreta123!"
                        }
                        """))
                .andExpect(status().isCreated());

        verify(authService).signUp("pedro@y.com", "Secreta123!");
    }

    @Test
    void save_invalidRequestSignUp_return400WithProblemDetail() throws Exception{
        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "email": "pedro@y",
                            "password": "Scra123"
                        }
                        """)) 
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(HttpStatus.SC_BAD_REQUEST))
                .andExpect(jsonPath("$.errors", allOf(hasKey("email"), hasKey("password"))))
                .andExpect(jsonPath("$.errors.*", everyItem(not(blankOrNullString()))));
    }

    @ParameterizedTest
    @CsvSource({
        "pedro@y.com, ''",         
        "'', Secreta123!",      
        "'', ''"                
    })
    void save_invalidEmailOrPassword_return400WithProblemDetail(String email, String password) throws Exception{
        mockMvc.perform(post("/api/auth/sign-up")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                            "email": "pedro@y",
                            "password": "Scra123"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(HttpStatus.SC_BAD_REQUEST))
                .andExpect(jsonPath("$.errors.*", everyItem(not(blankOrNullString()))));
    }

    @Test
    void save_duplicatedEmail_return409WithProblemDetail() throws Exception{
        doThrow(new EmailAlreadyRegisteredException()).when(authService).signUp(anyString(), anyString());

        mockMvc.perform(post("/api/auth/sign-up")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                        { "email": "pedro@y.com", "password": "Secreta123!" }
                        """))
            .andExpect(status().isConflict())
            .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(HttpStatus.SC_CONFLICT))
            .andExpect(jsonPath("$.detail", not(blankOrNullString())))
            .andExpect(jsonPath("$.detail", not(containsString("pedro@y.com"))));
    }
}