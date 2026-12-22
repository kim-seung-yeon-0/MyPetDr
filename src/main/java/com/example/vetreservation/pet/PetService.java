package com.example.vetreservation.pet;

import com.example.vetreservation.member.Member;
import com.example.vetreservation.member.MemberRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;
    private final MemberRepository memberRepository;

    // 반려동물 등록
    @Transactional
    public PetResponse register(Long memberId, PetRequest request) {
        Member member = memberRepository.findById(memberId).orElseThrow();

        Pet pet = new Pet(member, request.name(), request.species(), request.birthDate());
        petRepository.save(pet);

        return PetResponse.from(pet);
    }

    // 내 반려동물 목록
    @Transactional(readOnly = true)
    public List<PetResponse> getMyPets(Long memberId) {
        List<PetResponse> result = new ArrayList<>();
        for (Pet pet : petRepository.findByMemberId(memberId)) {
            result.add(PetResponse.from(pet));
        }
        return result;
    }
}
