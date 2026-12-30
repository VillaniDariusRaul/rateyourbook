package com.villanidarius.rateyourbook;

import com.jayway.jsonpath.JsonPath;
import com.villanidarius.rateyourbook.user.Role;
import com.villanidarius.rateyourbook.user.User;
import com.villanidarius.rateyourbook.user.UsersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

//logs in for real and uses the returned tokens, the data is rolled back after each test
@SpringBootTest(properties = "app.seed-books=false")
@AutoConfigureMockMvc
@Transactional
class LoginFlowTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UsersRepository usersRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void onlyTheAccessTokenOpensProtectedRoutes() throws Exception {
        String username = "test-" + UUID.randomUUID();
        usersRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode("test-password"))
                .role(Role.USER)
                .build());

        String body = mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + username + "\",\"password\":\"test-password\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String accessToken = JsonPath.read(body, "$.access_token");
        String refreshToken = JsonPath.read(body, "$.refresh_token");

        String url = "/api/v1/users/" + username;
        mockMvc.perform(get(url).header("Authorization", "Bearer " + accessToken)).andExpect(status().isOk());
        mockMvc.perform(get(url).header("Authorization", "Bearer " + refreshToken)).andExpect(status().isUnauthorized());
        //what Swagger sends if "Bearer " is pasted into the Authorize box too
        mockMvc.perform(get(url).header("Authorization", "Bearer Bearer " + accessToken)).andExpect(status().isUnauthorized());
        mockMvc.perform(get(url)).andExpect(status().isUnauthorized());
    }
}
