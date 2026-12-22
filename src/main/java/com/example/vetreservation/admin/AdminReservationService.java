package com.example.vetreservation.admin;

import com.example.vetreservation.common.BusinessException;
import com.example.vetreservation.notification.ReservationChangedEvent;
import com.example.vetreservation.reservation.Reservation;
import com.example.vetreservation.reservation.ReservationRepository;
import com.example.vetreservation.reservation.ReservationResponse;
import com.example.vetreservation.reservation.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminReservationService {

    private final ReservationRepository reservationRepository;
    private final ApplicationEventPublisher eventPublisher;

    // 하루 예약 모두 보기
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservations(LocalDate date) {
        List<ReservationResponse> result = new ArrayList<>();
        for (Reservation reservation
                : reservationRepository.findByStartTimeBetweenOrderByStartTime(
                        date.atStartOfDay(), date.atTime(LocalTime.MAX))) {
            result.add(ReservationResponse.from(reservation));
        }
        return result;
    }

    // 예약 상태 바꾸기
    @Transactional
    public ReservationResponse changeStatus(Long reservationId, ReservationStatus next) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "예약을 찾을 수 없습니다."));

        reservation.changeStatus(next);

        ReservationResponse response = ReservationResponse.from(reservation);
        eventPublisher.publishEvent(new ReservationChangedEvent(response));
        return response;
    }
}
