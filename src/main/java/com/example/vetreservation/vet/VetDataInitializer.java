package com.example.vetreservation.vet;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// 서버를 켤 때 수의사가 한 명도 없으면 기본 데이터를 넣는다
@Component
@RequiredArgsConstructor
public class VetDataInitializer implements CommandLineRunner {

    private final VetRepository vetRepository;

    @Override
    public void run(String... args) {
        if (vetRepository.count() > 0) {
            return;
        }

        vetRepository.save(new Vet("김민수", "내과"));
        vetRepository.save(new Vet("이지은", "외과"));
        vetRepository.save(new Vet("박준호", "피부과"));
    }
}
