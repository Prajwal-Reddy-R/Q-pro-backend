package com.queuewise.controller;

import com.queuewise.entity.Feedback;
import com.queuewise.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * DEVELOPER 4 - Post-Visit Feedback CRUD (/feedback/*)
 * LINKING NOTE: tokenId (UNIQUE!) references Dev 3's tokens.id (seed token id=7 has no feedback yet).
 * FRONTEND LINK: Used by dev4-analytics-feedback/api/feedbackApi.js
 */
@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping("/insert")
    public Feedback insert(@RequestBody Feedback feedback) {
        return feedbackService.insert(feedback);
    }

    @PostMapping("/insertmany")
    public List<Feedback> insertMany(@RequestBody List<Feedback> feedbackList) {
        return feedbackService.insertMany(feedbackList);
    }

    @GetMapping("/fetch")
    public List<Feedback> fetch() {
        return feedbackService.fetch();
    }

    @GetMapping("/fetchbyid/{id}")
    public Optional<Feedback> fetchById(@PathVariable Long id) {
        return feedbackService.fetchById(id);
    }

    @PutMapping("/update/{id}")
    public Feedback update(@PathVariable Long id, @RequestBody Feedback feedback) {
        return feedbackService.update(id, feedback);
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        feedbackService.delete(id);
        return "Feedback deleted successfully";
    }
}
