package com.example.vetreservation.pet;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {

    // 특정 보호자의 반려동물만 찾기
    List<Pet> findByMemberId(Long memberId);
}
