package com.example.vetreservation.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.vetreservation.common.BusinessException;
import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import com.example.vetreservation.pet.Pet;
import com.example.vetreservation.pet.PetRepository;
import com.example.vetreservation.pet.Species;
import com.example.vetreservation.vet.VetRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ReservationServiceTest {

    @Autowired
    ReservationService reservationService;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    PetRepository petRepository;

    @Autowired
    VetRepository vetRepository;

    Member kim;
    Member lee;
    Pet choco;
    Long vetId;
    LocalDateTime tomorrowTen = LocalDate.now().plusDays(1).atTime(10, 0);

    @BeforeEach
    void 준비한다() {
        kim = memberRepository.save(
                new Member("kim@test.com", "암호화된값", "김보호", "010-0000-0001"));
        lee = memberRepository.save(
                new Member("lee@test.com", "암호화된값", "이보호", "010-0000-0002"));
        choco = petRepository.save(new Pet(kim, "초코", Species.DOG, null));
        vetId = vetRepository.findAll().get(0).getId();
    }

    @Test
    void 예약하면_그_시간은_고를_수_없다() {
        reserve(kim, tomorrowTen);

        for (SlotResponse slot : reservationService.getSlots(vetId, tomorrowTen.toLocalDate())) {
            boolean isTen = slot.time().equals(tomorrowTen.toLocalTime());
            assertThat(slot.available()).isEqualTo(!isTen);
        }
    }

    @Test
    void 같은_시간에_두_번_예약할_수_없다() {
        reserve(kim, tomorrowTen);

        assertThatThrownBy(() -> reserve(kim, tomorrowTen))
                .isInstanceOf(BusinessException.class)
                .hasMessage("이미 예약된 시간입니다.");
    }

    @Test
    void 취소한_시간은_다시_예약할_수_있다() {
        ReservationResponse first = reserve(kim, tomorrowTen);
        reservationService.cancel(kim.getId(), first.id());

        ReservationResponse second = reserve(kim, tomorrowTen);

        assertThat(second.status()).isEqualTo(ReservationStatus.RESERVED);
    }

    @Test
    void 남의_예약은_취소할_수_없다() {
        ReservationResponse reservation = reserve(kim, tomorrowTen);

        assertThatThrownBy(() -> reservationService.cancel(lee.getId(), reservation.id()))
                .hasMessage("예약을 찾을 수 없습니다.");
    }

    @Test
    void 남의_반려동물로_예약할_수_없다() {
        assertThatThrownBy(() -> reserve(lee, tomorrowTen))
                .hasMessage("반려동물을 찾을 수 없습니다.");
    }

    @Test
    void 지난_시간과_진료_시간이_아닌_때는_예약할_수_없다() {
        assertThatThrownBy(() -> reserve(kim, tomorrowTen.minusDays(2)))
                .hasMessage("지난 시간은 예약할 수 없습니다.");
        assertThatThrownBy(() -> reserve(kim, tomorrowTen.plusMinutes(10)))
                .hasMessage("진료 시간이 아닙니다.");
        assertThatThrownBy(() -> reserve(kim, tomorrowTen.withHour(18)))
                .hasMessage("진료 시간이 아닙니다.");
    }

    private ReservationResponse reserve(Member member, LocalDateTime time) {
        return reservationService.reserve(member.getId(),
                new ReservationRequest(vetId, choco.getId(), time, "기침"));
    }
}
