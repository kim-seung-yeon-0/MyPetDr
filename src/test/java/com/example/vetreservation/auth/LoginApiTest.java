package com.example.vetreservation.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoginApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void 회원을_준비한다() {
        memberRepository.save(new Member("kim@test.com",
                passwordEncoder.encode("test1234!"), "김보호", "010-1234-5678"));
    }

    @Test
    void 로그인하면_내_정보를_볼_수_있다() throws Exception {
        MockHttpSession session = (MockHttpSession) login("kim@test.com", "test1234!")
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession();

        mockMvc.perform(get("/api/members/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("김보호"));
    }

    @Test
    void 비밀번호가_틀리면_로그인할_수_없다() throws Exception {
        login("kim@test.com", "wrong1234!").andExpect(status().isUnauthorized());
    }

    @Test
    void 로그인하지_않으면_내_정보를_볼_수_없다() throws Exception {
        mockMvc.perform(get("/api/members/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void CSRF_토큰이_없으면_로그인_요청을_막는다() throws Exception {
        mockMvc.perform(post("/api/login")
                        .param("email", "kim@test.com")
                        .param("password", "test1234!"))
                .andExpect(status().isForbidden());
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/login")
                .with(csrf())
                .param("email", email)
                .param("password", password));
    }
}
