package com.example.vetreservation.admin;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.vetreservation.auth.LoginMember;
import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import com.example.vetreservation.pet.Pet;
import com.example.vetreservation.pet.PetRepository;
import com.example.vetreservation.pet.Species;
import com.example.vetreservation.reservation.Reservation;
import com.example.vetreservation.reservation.ReservationRepository;
import com.example.vetreservation.vet.VetRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminReservationApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PetRepository petRepository;

    @Autowired
    VetRepository vetRepository;

    @Autowired
    ReservationRepository reservationRepository;

    LoginMember owner;
    LoginMember admin;
    Long reservationId;
    LocalDate tomorrow = LocalDate.now().plusDays(1);

    @BeforeEach
    void 준비한다() {
        Member kim = memberRepository.save(
                new Member("kim@test.com", "암호화된값", "김보호", "010-0000-0001"));
        owner = LoginMember.from(kim);
        admin = LoginMember.from(memberRepository.save(
                Member.createAdmin("boss@test.com", "암호화된값", "관리자")));
        Pet choco = petRepository.save(new Pet(kim, "초코", Species.DOG, null));
        reservationId = reservationRepository.save(new Reservation(
                choco, vetRepository.findAll().get(0), tomorrow.atTime(10, 0), "기침")).getId();
    }

    @Test
    void 관리자는_하루_예약을_볼_수_있다() throws Exception {
        mockMvc.perform(get("/api/admin/reservations?date=" + tomorrow).with(user(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].petName").value("초코"));
    }

    @Test
    void 보호자는_관리자_기능을_쓸_수_없다() throws Exception {
        mockMvc.perform(get("/api/admin/reservations?date=" + tomorrow).with(user(owner)))
                .andExpect(status().isForbidden());
        changeStatus(owner, "CHECKED_IN").andExpect(status().isForbidden());
    }

    @Test
    void 순서에_맞게만_상태를_바꿀_수_있다() throws Exception {
        // 접수하지 않고 바로 완료할 수는 없다
        changeStatus(admin, "COMPLETED").andExpect(status().isConflict());

        changeStatus(admin, "CHECKED_IN").andExpect(status().isOk());
        changeStatus(admin, "COMPLETED").andExpect(status().isOk());

        // 끝난 진료는 취소할 수 없다
        changeStatus(admin, "CANCELED").andExpect(status().isConflict());
    }

    private ResultActions changeStatus(LoginMember member, String next) throws Exception {
        return mockMvc.perform(
                patch("/api/admin/reservations/" + reservationId + "/status")
                        .with(user(member)).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"" + next + "\"}"));
    }
}
