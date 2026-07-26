package com.example.service;

import com.example.model.UserHistory;
import com.example.repository.UserHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserHistoryService {

    private final UserHistoryRepository userHistoryRepository;

    public UserHistoryService(UserHistoryRepository userHistoryRepository) {
        this.userHistoryRepository = userHistoryRepository;
    }

    public List<UserHistory> getUserHistory(Long userId) {
        return userHistoryRepository.findByUserId(userId);
    }

    public UserHistory recordAttempt(Long userId, Long challengeId, boolean success) {
        UserHistory history = new UserHistory();
        history.setUserId(userId);
        history.setChallengeId(challengeId);
        history.setSuccess(success);
        return userHistoryRepository.save(history);
    }
}
