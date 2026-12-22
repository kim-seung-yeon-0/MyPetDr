package com.example.vetreservation.vet;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VetApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void 로그인하지_않아도_수의사_목록을_볼_수_있다() throws Exception {
        mockMvc.perform(get("/api/vets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("김민수"))
                .andExpect(jsonPath("$[0].specialty").value("내과"));
    }

    @Test
    void 다른_주소는_로그인해야_한다() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().is3xxRedirection());
    }
}
