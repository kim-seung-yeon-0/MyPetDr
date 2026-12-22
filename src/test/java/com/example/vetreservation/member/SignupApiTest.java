package com.example.vetreservation.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SignupApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Test
    void 가입하면_비밀번호는_암호화되고_응답에는_안_나온다() throws Exception {
        signup("kim@test.com", "test1234!")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("kim@test.com"))
                .andExpect(jsonPath("$.password").doesNotExist());

        Member member = memberRepository.findAll().get(0);
        assertThat(member.getPassword()).isNotEqualTo("test1234!");
        assertThat(passwordEncoder.matches("test1234!", member.getPassword())).isTrue();
    }

    @Test
    void 관리자로_가입하려고_해도_보호자가_된다() throws Exception {
        signup("kim@test.com", "test1234!").andExpect(status().isCreated());

        assertThat(memberRepository.findAll().get(0).getRole()).isEqualTo(Role.OWNER);
    }

    @Test
    void 같은_이메일로_두_번_가입할_수_없다() throws Exception {
        signup("kim@test.com", "test1234!").andExpect(status().isCreated());

        signup("kim@test.com", "other1234!")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이미 가입된 이메일입니다."));
    }

    @Test
    void 이메일_형식이_틀리면_가입할_수_없다() throws Exception {
        signup("kim", "test1234!")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이메일 형식이 올바르지 않습니다."));
    }

    @Test
    void 비밀번호가_짧으면_가입할_수_없다() throws Exception {
        signup("kim@test.com", "1234").andExpect(status().isBadRequest());
    }

    @Test
    void JSON_모양이_잘못되면_400을_돌려준다() throws Exception {
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("잘못된 값"))
                .andExpect(status().isBadRequest());
    }

    // 가입 요청을 보낸다. 일부러 role에 ADMIN을 넣어본다.
    private ResultActions signup(String email, String password) throws Exception {
        String json = """
                {
                  "email": "%s",
                  "password": "%s",
                  "name": "김보호",
                  "phone": "010-1234-5678",
                  "role": "ADMIN"
                }
                """.formatted(email, password);

        return mockMvc.perform(post("/api/members")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
