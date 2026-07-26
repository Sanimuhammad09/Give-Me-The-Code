package com.example.controller;

import com.example.model.User;
import com.example.model.UserHistory;
import com.example.repository.UserRepository;
import com.example.service.UserHistoryService;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/history")
public class UserHistoryController {

    private final UserHistoryService userHistoryService;
    private final UserRepository userRepository;

    public UserHistoryController(UserHistoryService userHistoryService, UserRepository userRepository) {
        this.userHistoryService = userHistoryService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public CollectionModel<EntityModel<UserHistory>> getMyHistory() {
        Long userId = getCurrentUserId();
        List<EntityModel<UserHistory>> historyList = userHistoryService.getUserHistory(userId).stream()
                .map(this::toModel)
                .collect(Collectors.toList());

        return CollectionModel.of(historyList,
                linkTo(methodOn(UserHistoryController.class).getMyHistory()).withSelfRel());
    }

    @PostMapping("/attempt")
    public ResponseEntity<EntityModel<UserHistory>> recordAttempt(
            @RequestParam Long challengeId,
            @RequestParam boolean success) {
        Long userId = getCurrentUserId();
        UserHistory history = userHistoryService.recordAttempt(userId, challengeId, success);
        return ResponseEntity.ok(toModel(history));
    }

    private EntityModel<UserHistory> toModel(UserHistory history) {
        return EntityModel.of(history,
                linkTo(methodOn(ChallengeController.class).getChallengeById(history.getChallengeId())).withRel("challenge"));
    }

    private Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
