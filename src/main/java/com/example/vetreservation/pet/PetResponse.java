package com.example.vetreservation.pet;

import java.time.LocalDate;

// 화면에 보내줄 반려동물 정보
public record PetResponse(Long id, String name, Species species, LocalDate birthDate) {

    public static PetResponse from(Pet pet) {
        return new PetResponse(
                pet.getId(), pet.getName(), pet.getSpecies(), pet.getBirthDate());
    }
}
