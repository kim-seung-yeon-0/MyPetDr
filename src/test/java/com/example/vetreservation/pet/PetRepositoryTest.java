package com.example.vetreservation.pet;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class PetRepositoryTest {

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PetRepository petRepository;

    @Test
    void 보호자의_반려동물만_찾는다() {
        // 준비: 보호자 두 명과 반려동물 세 마리
        Member kim = memberRepository.save(
                new Member("kim@test.com", "암호화된값", "김보호", "010-0000-0001"));
        Member lee = memberRepository.save(
                new Member("lee@test.com", "암호화된값", "이보호", "010-0000-0002"));

        petRepository.save(new Pet(kim, "초코", Species.DOG, LocalDate.of(2022, 3, 1)));
        petRepository.save(new Pet(kim, "나비", Species.CAT, null));
        petRepository.save(new Pet(lee, "콩이", Species.DOG, null));

        // 실행: 김보호의 반려동물 찾기
        List<Pet> pets = petRepository.findByMemberId(kim.getId());

        // 확인: 초코와 나비만 나와야 한다
        assertThat(pets).extracting(Pet::getName)
                .containsExactlyInAnyOrder("초코", "나비");
    }
}
