package com.example.vetreservation.reservation;

import com.example.vetreservation.common.BusinessException;
import com.example.vetreservation.notification.ReservationChangedEvent;
import com.example.vetreservation.pet.Pet;
import com.example.vetreservation.pet.PetRepository;
import com.example.vetreservation.vet.Vet;
import com.example.vetreservation.vet.VetRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final VetRepository vetRepository;
    private final PetRepository petRepository;
    private final ApplicationEventPublisher eventPublisher;

    // 예약하기
    @Transactional
    public ReservationResponse reserve(Long memberId, ReservationRequest request) {
        // 1. 예약할 수 있는 시간인지 확인
        checkTime(request.startTime());

        // 2. 수의사를 잠근다. 다른 조회보다 먼저 해야 한다!
        Vet vet = vetRepository.findByIdWithLock(request.vetId())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "수의사를 찾을 수 없습니다."));

        // 3. 내 반려동물인지 확인
        Pet pet = petRepository.findById(request.petId())
                .filter(found -> found.getMember().getId().equals(memberId))
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "반려동물을 찾을 수 없습니다."));

        // 4. 이미 예약된 시간인지 확인
        if (reservationRepository.existsByVetIdAndStartTimeAndStatusNot(
                vet.getId(), request.startTime(), ReservationStatus.CANCELED)) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 예약된 시간입니다.");
        }

        // 5. 저장
        Reservation reservation = reservationRepository.save(
                new Reservation(pet, vet, request.startTime(), request.symptom()));

        // 6. 예약이 생겼다고 알린다
        ReservationResponse response = ReservationResponse.from(reservation);
        eventPublisher.publishEvent(new ReservationChangedEvent(response));
        return response;
    }

    // 내 예약 목록
    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(Long memberId) {
        List<ReservationResponse> result = new ArrayList<>();
        for (Reservation reservation
                : reservationRepository.findByMemberIdOrderByStartTimeDesc(memberId)) {
            result.add(ReservationResponse.from(reservation));
        }
        return result;
    }

    // 내 예약 취소
    @Transactional
    public void cancel(Long memberId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .filter(found -> found.getMember().getId().equals(memberId))
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "예약을 찾을 수 없습니다."));

        reservation.changeStatus(ReservationStatus.CANCELED);
        eventPublisher.publishEvent(
                new ReservationChangedEvent(ReservationResponse.from(reservation)));
    }

    // 수의사의 하루 예약 시간표
    @Transactional(readOnly = true)
    public List<SlotResponse> getSlots(Long vetId, LocalDate date) {
        List<Reservation> reservations =
                reservationRepository.findByVetIdAndStartTimeBetweenAndStatusNot(
                        vetId, date.atStartOfDay(), date.atTime(LocalTime.MAX),
                        ReservationStatus.CANCELED);

        Set<LocalTime> reservedTimes = new HashSet<>();
        for (Reservation reservation : reservations) {
            reservedTimes.add(reservation.getStartTime().toLocalTime());
        }

        LocalDateTime now = LocalDateTime.now();
        List<SlotResponse> slots = new ArrayList<>();
        for (LocalTime time : ClinicHours.getTimes()) {
            boolean available = !reservedTimes.contains(time) && date.atTime(time).isAfter(now);
            slots.add(new SlotResponse(time, available));
        }
        return slots;
    }

    private void checkTime(LocalDateTime startTime) {
        if (!startTime.isAfter(LocalDateTime.now())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "지난 시간은 예약할 수 없습니다.");
        }
        if (!ClinicHours.getTimes().contains(startTime.toLocalTime())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "진료 시간이 아닙니다.");
        }
    }
}
