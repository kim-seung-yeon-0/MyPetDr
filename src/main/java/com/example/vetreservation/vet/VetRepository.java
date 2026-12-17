package com.example.vetreservation.vet;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VetRepository extends JpaRepository<Vet, Long> {

    // 수의사 한 줄을 잠그면서 가져온다. 다른 예약은 여기서 차례를 기다린다
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from Vet v where v.id = :id")
    Optional<Vet> findByIdWithLock(@Param("id") Long id);
}
