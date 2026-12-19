
package com.queuewise.Controller;

import com.queuewise.Entity.Feedback;
import com.queuewise.Service.FeedbackService;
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
    public List<Feedback> insertMany(
            @RequestBody List<Feedback> feedbackList) {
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
    public Feedback update(
            @PathVariable Long id,
            @RequestBody Feedback feedback) {
        return feedbackService.update(id, feedback);
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        feedbackService.delete(id);
        return "Feedback deleted successfully";
    }
}
