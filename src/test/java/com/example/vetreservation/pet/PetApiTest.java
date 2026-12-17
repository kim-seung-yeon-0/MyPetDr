package com.example.vetreservation.pet;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.vetreservation.auth.LoginMember;
import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PetApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PetRepository petRepository;

    LoginMember kim;

    @BeforeEach
    void 보호자_두_명을_준비한다() {
        kim = LoginMember.from(memberRepository.save(
                new Member("kim@test.com", "암호화된값", "김보호", "010-0000-0001")));
        Member lee = memberRepository.save(
                new Member("lee@test.com", "암호화된값", "이보호", "010-0000-0002"));
        petRepository.save(new Pet(lee, "콩이", Species.DOG, null));
    }

    @Test
    void 등록하면_내_목록에만_보인다() throws Exception {
        mockMvc.perform(post("/api/pets").with(user(kim)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "초코", "species": "DOG", "birthDate": null}
                                """))
                .andExpect(status().isCreated());

        // 이보호의 콩이는 나오지 않아야 한다
        mockMvc.perform(get("/api/pets").with(user(kim)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("초코"));
    }

    @Test
    void 없는_동물_종류는_등록할_수_없다() throws Exception {
        mockMvc.perform(post("/api/pets").with(user(kim)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "초코", "species": "DRAGON"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
