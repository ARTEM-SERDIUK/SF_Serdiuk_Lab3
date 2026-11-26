package com.example.lab3.repository;

import com.example.lab3.model.Candidate;
import com.example.lab3.model.Poll;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PollRepository {
    private final Map<Long, Poll> storage = new LinkedHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public PollRepository() {
        save("Найкраща мова програмування", "Артем", List.of("Java", "C++", "Python"));
        save("Куди йдемо після пар?", "Ваня", List.of("На Поляну", "Додому спати", "В АТБ"));
    }

    public Poll save(String title, String ownerName, List<String> candidateNames) {
        long pollId = idCounter.getAndIncrement();
        List<Candidate> candidates = new ArrayList<>();
        long candId = 1;
        for (String name : candidateNames) {
            if (!name.isBlank()) {
                candidates.add(new Candidate(candId++, name.trim()));
            }
        }
        Poll poll = new Poll(pollId, title, ownerName, candidates);
        storage.put(pollId, poll);
        return poll;
    }

    public Collection<Poll> findAll() {
        return storage.values();
    }

    public Poll findById(Long id) {
        return storage.get(id);
    }
}