package com.example.controller;

import com.example.model.Challenge;
import com.example.service.ChallengeService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

    private final ChallengeService challengeService;

    public ChallengeController(ChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @GetMapping
    public CollectionModel<EntityModel<Challenge>> getAllChallenges() {
        List<EntityModel<Challenge>> challenges = challengeService.getChallenges().stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(challenges,
                linkTo(methodOn(ChallengeController.class).getAllChallenges()).withSelfRel());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Challenge>> getChallengeById(@PathVariable Long id) {
        return challengeService.getChallengeById(id)
                .map(challenge -> ResponseEntity.ok(toModel(challenge)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/daily")
    public ResponseEntity<EntityModel<Challenge>> fetchDailyChallenge() {
        Challenge challenge = challengeService.fetchDailyChallenge();
        if (challenge != null) {
            return ResponseEntity.ok(toModel(challenge));
        }
        return ResponseEntity.badRequest().build();
    }

    private EntityModel<Challenge> toModel(Challenge challenge) {
        return EntityModel.of(challenge,
                linkTo(methodOn(ChallengeController.class).getChallengeById(challenge.getId())).withSelfRel(),
                linkTo(methodOn(ChallengeController.class).getAllChallenges()).withRel("challenges"),
                linkTo(methodOn(UserHistoryController.class).recordAttempt(challenge.getId(), true)).withRel("record_success"),
                linkTo(methodOn(UserHistoryController.class).recordAttempt(challenge.getId(), false)).withRel("record_failure"));
    }
}
