package com.example.vetreservation.vet;

// 화면에 보내줄 수의사 정보
public record VetResponse(Long id, String name, String specialty) {

    public static VetResponse from(Vet vet) {
        return new VetResponse(vet.getId(), vet.getName(), vet.getSpecialty());
    }
}
