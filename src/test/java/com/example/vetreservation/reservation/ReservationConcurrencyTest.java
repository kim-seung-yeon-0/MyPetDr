package com.example.vetreservation.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.vetreservation.common.BusinessException;
import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import com.example.vetreservation.pet.Pet;
import com.example.vetreservation.pet.PetRepository;
import com.example.vetreservation.pet.Species;
import com.example.vetreservation.vet.VetRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// 여러 명이 동시에 예약해야 하므로 여기에는 @Transactional을 붙이지 않는다
@SpringBootTest
class ReservationConcurrencyTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PetRepository petRepository;

    @Autowired
    VetRepository vetRepository;

    // 자동으로 되돌려지지 않으니 직접 치운다
    @AfterEach
    void 정리한다() {
        reservationRepository.deleteAll();
        petRepository.deleteAll();
        memberRepository.deleteAll();
    }

    @Test
    void 열_명이_동시에_예약해도_한_명만_성공한다() throws Exception {
        Member kim = memberRepository.save(
                new Member("kim@test.com", "암호화된값", "김보호", "010-0000-0001"));
        Pet choco = petRepository.save(new Pet(kim, "초코", Species.DOG, null));
        Long vetId = vetRepository.findAll().get(0).getId();
        ReservationRequest request = new ReservationRequest(
                vetId, choco.getId(), LocalDate.now().plusDays(1).atTime(10, 0), "기침");

        CountDownLatch startSignal = new CountDownLatch(1); // 출발 신호
        List<Future<Boolean>> results = new ArrayList<>();

        try (ExecutorService people = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < 10; i++) {
                results.add(people.submit(() -> {
                    startSignal.await(); // 신호가 올 때까지 기다린다
                    try {
                        reservationService.reserve(kim.getId(), request);
                        return true;
                    } catch (BusinessException e) {
                        return false; // 이미 예약된 시간
                    }
                }));
            }
            startSignal.countDown(); // 출발!
        }

        int success = 0;
        for (Future<Boolean> result : results) {
            if (result.get()) {
                success++;
            }
        }
        assertThat(success).isEqualTo(1);
        assertThat(reservationRepository.count()).isEqualTo(1);
    }
}
