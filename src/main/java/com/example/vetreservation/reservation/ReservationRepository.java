package com.example.vetreservation.reservation;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 그 수의사의 그 시간에 (이 상태가 아닌) 예약이 있는지
    boolean existsByVetIdAndStartTimeAndStatusNot(
            Long vetId, LocalDateTime startTime, ReservationStatus status);

    // 그 수의사의 하루 예약 (이 상태는 빼고)
    List<Reservation> findByVetIdAndStartTimeBetweenAndStatusNot(
            Long vetId, LocalDateTime start, LocalDateTime end, ReservationStatus status);

    // 내 예약 목록. 연결된 정보도 한 번에 가져온다
    @EntityGraph(attributePaths = {"member", "pet", "vet"})
    List<Reservation> findByMemberIdOrderByStartTimeDesc(Long memberId);

    // 하루 예약 전체 (관리자용)
    @EntityGraph(attributePaths = {"member", "pet", "vet"})
    List<Reservation> findByStartTimeBetweenOrderByStartTime(
            LocalDateTime start, LocalDateTime end);
}
