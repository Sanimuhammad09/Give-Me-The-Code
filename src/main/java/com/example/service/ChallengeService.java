package com.example.service;

import com.example.model.Challenge;
import com.example.repository.ChallengeRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@Service
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final RestTemplate restTemplate;

    public ChallengeService(ChallengeRepository challengeRepository, RestTemplate restTemplate) {
        this.challengeRepository = challengeRepository;
        this.restTemplate = restTemplate;
    }

    public List<Challenge> getChallenges() {
        return challengeRepository.findAll();
    }

    public Optional<Challenge> getChallengeById(Long id) {
        return challengeRepository.findById(id);
    }

    @SuppressWarnings("unchecked")
    public Challenge fetchDailyChallenge() {
        String url = "https://leetcode.com/graphql";
        
        String query = "query questionOfToday { activeDailyCodingChallengeQuestion { date question { difficulty title } } }";
        
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("query", query);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            Map<String, Object> body = response.getBody();
            if (body != null && body.containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) body.get("data");
                Map<String, Object> activeQuestion = (Map<String, Object>) data.get("activeDailyCodingChallengeQuestion");
                Map<String, Object> question = (Map<String, Object>) activeQuestion.get("question");
                
                String title = (String) question.get("title");
                String difficulty = (String) question.get("difficulty");
                
                Challenge challenge = new Challenge();
                challenge.setTitle(title);
                challenge.setDifficulty(difficulty);
                return challengeRepository.save(challenge);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return null;
    }
}
