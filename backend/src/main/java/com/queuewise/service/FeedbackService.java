package com.queuewise.service;

import com.queuewise.entity.Feedback;
import com.queuewise.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback insert(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> insertMany(List<Feedback> feedbackList) {
        return feedbackRepository.saveAll(feedbackList);
    }

    public List<Feedback> fetch() {
        return feedbackRepository.findAll();
    }

    public Optional<Feedback> fetchById(Long id) {
        return feedbackRepository.findById(id);
    }

    public Feedback update(Long id, Feedback feedback) {
        Feedback existing = feedbackRepository.findById(id).orElse(null);
        if (existing != null) {
            if (feedback.getRating() != null) existing.setRating(feedback.getRating());
            if (feedback.getWaitSatisfaction() != null) existing.setWaitSatisfaction(feedback.getWaitSatisfaction());
            if (feedback.getComment() != null) existing.setComment(feedback.getComment());
            return feedbackRepository.save(existing);
        }
        return null;
    }

    public void delete(Long id) {
        feedbackRepository.deleteById(id);
    }
}
