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
    FeedbackRepository feedbackRepository;

    // Insert one feedback
    public Feedback insert(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    // Insert multiple feedback records
    public List<Feedback> insertMany(List<Feedback> feedbackList) {
        return feedbackRepository.saveAll(feedbackList);
    }

    // Fetch all feedback
    public List<Feedback> fetch() {
        return feedbackRepository.findAll();
    }

    // Fetch feedback by ID
    public Optional<Feedback> fetchById(long id) {
        return feedbackRepository.findById(id);
    }

    // Update feedback
    public Feedback update(Integer id, Feedback feedback) {
        feedback.setId(id);
        return feedbackRepository.save(feedback);
    }

    // Delete feedback
    public void delete(long id) {
        feedbackRepository.deleteById(id);
    }
}

