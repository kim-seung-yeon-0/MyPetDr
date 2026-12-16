package com.example.vetreservation.vet;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VetService {

    private final VetRepository vetRepository;

    // 수의사 전체 목록 조회
    @Transactional(readOnly = true)
    public List<VetResponse> getVets() {
        List<Vet> vets = vetRepository.findAll();

        List<VetResponse> result = new ArrayList<>();
        for (Vet vet : vets) {
            result.add(VetResponse.from(vet));
        }
        return result;
    }
}
