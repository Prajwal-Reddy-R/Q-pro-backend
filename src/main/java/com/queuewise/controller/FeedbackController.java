
package com.queuewise.controller;

import com.queuewise.entity.Feedback;
import com.queuewise.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    FeedbackService feedbackService;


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
    public Optional<Feedback> fetchById(@PathVariable Integer id) {
        return feedbackService.fetchById(id);
    }


    @PutMapping("/update/{id}")
    public Feedback update(@PathVariable Integer id, @RequestBody Feedback feedback) {
        return feedbackService.update(id, feedback);
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        feedbackService.delete(id);
        return "Feedback deleted successfully";
    }
}

