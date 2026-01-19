package com.acme.auth;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void returnsBearerTokenOnLogin() throws Exception {
        when(authService.login("shopper@example.com", "secret")).thenReturn(Optional.of("abc"));

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"shopper@example.com\",\"password\":\"secret\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("abc"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void returnsUnauthorizedForBadCredentials() throws Exception {
        when(authService.login("shopper@example.com", "wrong")).thenReturn(Optional.empty());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"shopper@example.com\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void introspectsActiveToken() throws Exception {
        when(authService.subjectOf("abc")).thenReturn(Optional.of("shopper@example.com"));

        mockMvc.perform(post("/introspect").contentType(MediaType.APPLICATION_JSON).content("{\"token\":\"abc\"}"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.subject").value("shopper@example.com"));
    }

    @Test
    void introspectsUnknownTokenAsInactive() throws Exception {
        when(authService.subjectOf("nope")).thenReturn(Optional.empty());

        mockMvc.perform(post("/introspect").contentType(MediaType.APPLICATION_JSON).content("{\"token\":\"nope\"}"))
                .andExpect(jsonPath("$.active").value(false));
    }
}
