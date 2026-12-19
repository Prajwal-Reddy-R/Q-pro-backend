
package com.queuewise.Service;

import com.queuewise.Entity.Feedback;
import com.queuewise.Entity.Token;
import com.queuewise.Repository.FeedbackRepository;
import com.queuewise.Repository.TokenRepository;
import com.queuewise.dto.analytics.FeedbackSubmitRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    FeedbackRepository feedbackRepository;

    @Autowired
    TokenRepository tokenRepository;

    // Submit feedback for a token
    @Transactional
    public Feedback submitFeedback(FeedbackSubmitRequest request) {

        if (request == null || request.tokenId() == null) {
            throw new IllegalArgumentException("Token ID is required");
        }

        Token token = tokenRepository.findById(request.tokenId())
                .orElseThrow(() ->
                        new RuntimeException("Token not found"));

        if (feedbackRepository.existsByTokenId(request.tokenId())) {
            throw new IllegalArgumentException(
                    "Feedback already submitted for this token");
        }

        validateRatings(request.rating(), request.waitSatisfaction());

        Feedback feedback = new Feedback();

        feedback.setTenantId(token.getTenantId());
        feedback.setBranchId(token.getBranchId());
        feedback.setTokenId(token.getId());
        feedback.setServiceId(token.getServiceId());
        feedback.setCounterId(token.getCounterId());
        feedback.setCustomerId(token.getCustomerId());

        feedback.setRating(request.rating());
        feedback.setWaitSatisfaction(request.waitSatisfaction());
        feedback.setComment(request.comments());

        return feedbackRepository.save(feedback);
    }

    // Validate ratings
    private void validateRatings(Integer rating, Integer waitSatisfaction) {

        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5");
        }

        if (waitSatisfaction == null ||
                waitSatisfaction < 1 ||
                waitSatisfaction > 5) {
            throw new IllegalArgumentException(
                    "Wait satisfaction must be between 1 and 5");
        }
    }

    // Insert one feedback
    @Transactional
    public Feedback insert(Feedback feedback) {

        if (feedback == null) {
            throw new IllegalArgumentException("Feedback is required");
        }

        if (feedback.getTokenId() == null) {
            throw new IllegalArgumentException("Token ID is required");
        }

        validateRatings(
                feedback.getRating(),
                feedback.getWaitSatisfaction()
        );

        Token token = tokenRepository.findById(feedback.getTokenId())
                .orElseThrow(() ->
                        new RuntimeException("Token not found"));

        if (feedbackRepository.existsByTokenId(feedback.getTokenId())) {
            throw new IllegalArgumentException(
                    "Feedback already submitted for this token");
        }

        feedback.setTenantId(token.getTenantId());
        feedback.setBranchId(token.getBranchId());
        feedback.setServiceId(token.getServiceId());
        feedback.setCounterId(token.getCounterId());
        feedback.setCustomerId(token.getCustomerId());

        return feedbackRepository.save(feedback);
    }

    // Insert multiple feedback records
    @Transactional
    public List<Feedback> insertMany(List<Feedback> feedbackList) {

        if (feedbackList == null || feedbackList.isEmpty()) {
            throw new IllegalArgumentException(
                    "Feedback list cannot be empty");
        }

        for (Feedback feedback : feedbackList) {

            if (feedback == null || feedback.getTokenId() == null) {
                throw new IllegalArgumentException(
                        "Token ID is required");
            }

            validateRatings(
                    feedback.getRating(),
                    feedback.getWaitSatisfaction()
            );

            Token token = tokenRepository.findById(feedback.getTokenId())
                    .orElseThrow(() ->
                            new RuntimeException("Token not found"));

            if (feedbackRepository.existsByTokenId(feedback.getTokenId())) {
                throw new IllegalArgumentException(
                        "Feedback already exists for token "
                                + feedback.getTokenId());
            }

            feedback.setTenantId(token.getTenantId());
            feedback.setBranchId(token.getBranchId());
            feedback.setServiceId(token.getServiceId());
            feedback.setCounterId(token.getCounterId());
            feedback.setCustomerId(token.getCustomerId());
        }

        return feedbackRepository.saveAll(feedbackList);
    }

    // Fetch all feedback
    public List<Feedback> fetch() {
        return feedbackRepository.findAll();
    }

    // Fetch feedback by ID
    public Optional<Feedback> fetchById(Long id) {
        return feedbackRepository.findById(id);
    }

    // Update feedback
    @Transactional
    public Feedback update(Long id, Feedback feedback) {

        Feedback existing = feedbackRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Feedback not found"));

        if (feedback == null) {
            throw new IllegalArgumentException("Feedback is required");
        }

        validateRatings(
                feedback.getRating(),
                feedback.getWaitSatisfaction()
        );

        existing.setRating(feedback.getRating());
        existing.setWaitSatisfaction(feedback.getWaitSatisfaction());
        existing.setComment(feedback.getComment());

        return feedbackRepository.save(existing);
    }

    // Delete feedback
    public void delete(Long id) {

        if (!feedbackRepository.existsById(id)) {
            throw new RuntimeException("Feedback not found");
        }

        feedbackRepository.deleteById(id);
    }
}
