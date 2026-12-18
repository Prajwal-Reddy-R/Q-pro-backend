package com.queuewise.controller;

import com.queuewise.entity.WaitPrediction;
import com.queuewise.service.WaitPredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wait-predictions")
public class WaitPredictionController {

    @Autowired
    private WaitPredictionService waitPredictionService;

    @PostMapping("/insert")
    public WaitPrediction insert(@RequestBody WaitPrediction waitPrediction) {
        return waitPredictionService.insert(waitPrediction);
    }

    @PostMapping("/insertmany")
    public List<WaitPrediction> insertmany(@RequestBody List<WaitPrediction> waitPredictions) {
        return waitPredictionService.insertmany(waitPredictions);
    }

    @GetMapping("/fetch")
    public List<WaitPrediction> fetch() {
        return waitPredictionService.fetch();
    }

    @GetMapping("/fetch/{id}")
    public WaitPrediction fetchbyid(@PathVariable Long id) {
        return waitPredictionService.fetchbyid(id);
    }

    @PutMapping("/update/{id}")
    public WaitPrediction update(@PathVariable Long id, @RequestBody WaitPrediction w) {
        return waitPredictionService.update(id, w);
    }

    @DeleteMapping("/delete/{id}")
    public String deletebyid(@PathVariable Long id) {
        return waitPredictionService.deletebyid(id);
    }
}
