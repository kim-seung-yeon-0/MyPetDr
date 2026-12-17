package com.example.vetreservation.reservation;

import com.example.vetreservation.common.BusinessException;
import com.example.vetreservation.member.Member;
import com.example.vetreservation.pet.Pet;
import com.example.vetreservation.vet.Vet;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Entity
@Table(name = "reservation")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(length = 200)
    private String symptom;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // 두 사람이 같은 예약을 동시에 고치는 것을 알아채기 위한 번호
    @Version
    private Long version;

    public Reservation(Pet pet, Vet vet, LocalDateTime startTime, String symptom) {
        this.member = pet.getMember();
        this.pet = pet;
        this.vet = vet;
        this.startTime = startTime;
        this.symptom = symptom;
        this.status = ReservationStatus.RESERVED;
        this.createdAt = LocalDateTime.now();
    }

    public void changeStatus(ReservationStatus next) {
        if (!status.canChangeTo(next)) {
            throw new BusinessException(HttpStatus.CONFLICT, "지금 상태에서는 바꿀 수 없습니다.");
        }
        this.status = next;
    }
}
