package com.example.lab3.service;

import com.example.lab3.config.AppConfig.UrlGenerator;
import com.example.lab3.model.Candidate;
import com.example.lab3.model.Poll;
import com.example.lab3.model.VoteReceipt;
import com.example.lab3.repository.PollRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Service
public class PollService {

    private final PollRepository pollRepository;

    private UrlGenerator urlGenerator;

    @Autowired
    private ObjectProvider<VoteReceipt> receiptProvider;

    @Autowired
    public PollService(PollRepository pollRepository) {
        this.pollRepository = pollRepository;
    }

    @Autowired
    public void setUrlGenerator(UrlGenerator urlGenerator) {
        this.urlGenerator = urlGenerator;
    }

    public Collection<Poll> getAllPolls() {
        return pollRepository.findAll();
    }

    public Poll getPoll(Long id) {
        return pollRepository.findById(id);
    }

    public Poll createPoll(String title, String ownerName, String candidatesCsv) {
        List<String> names = Arrays.asList(candidatesCsv.split(","));
        return pollRepository.save(title, ownerName, names);
    }

    public String vote(Long pollId, Long candidateId, String voterName) {
        Poll poll = pollRepository.findById(pollId);
        if (poll == null) return "Голосування не знайдено.";
        if (!poll.isActive()) return "Помилка: голосування вже зупинено!";
        if (voterName == null || voterName.isBlank()) return "Введіть ваше ім'я!";

        String cleanName = voterName.trim();
        if (poll.getVotedUsers().contains(cleanName.toLowerCase())) {
            return "Помилка: користувач '" + cleanName + "' вже голосував у цьому опитуванні!";
        }

        for (Candidate c : poll.getCandidates()) {
            if (c.getId().equals(candidateId)) {
                c.incrementVotes();
                poll.getVotedUsers().add(cleanName.toLowerCase());
                VoteReceipt receipt = receiptProvider.getObject();
                return "Голос зараховано! " + receipt.getInfo(cleanName, c.getName());
            }
        }
        return "Претендента не знайдено.";
    }

    public void togglePollStatus(Long pollId) {
        Poll poll = pollRepository.findById(pollId);
        if (poll != null) {
            poll.setActive(!poll.isActive());
        }
    }

    public String getVoteUrl(Long pollId) {
        return urlGenerator.getVoteUrl(pollId);
    }

    public String getResultsUrl(Long pollId) {
        return urlGenerator.getResultsUrl(pollId);
    }
}