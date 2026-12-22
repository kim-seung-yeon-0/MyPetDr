package com.example.vetreservation.pet;

import com.example.vetreservation.auth.LoginMember;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetResponse register(@AuthenticationPrincipal LoginMember loginMember,
                                @Valid @RequestBody PetRequest request) {
        return petService.register(loginMember.id(), request);
    }

    @GetMapping
    public List<PetResponse> getMyPets(@AuthenticationPrincipal LoginMember loginMember) {
        return petService.getMyPets(loginMember.id());
    }
}
