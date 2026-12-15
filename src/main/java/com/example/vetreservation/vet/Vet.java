package com.example.vetreservation.vet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "vet")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    // 진료 과목 (예: 내과, 외과)
    @Column(nullable = false, length = 50)
    private String specialty;

    public Vet(String name, String specialty) {
        this.name = name;
        this.specialty = specialty;
    }
}
