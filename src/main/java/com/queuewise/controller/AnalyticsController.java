package com.queuewise.controller;

import com.queuewise.entity.Analytics;
import com.queuewise.service.AnalyticsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    AnalyticsService analyticsService;


    @PostMapping("/insert")
    public Analytics insert(@RequestBody Analytics analytics) {
        return analyticsService.insert(analytics);
    }


    @PostMapping("/insertmany")
    public List<Analytics> insertmany(
            @RequestBody List<Analytics> analytics) {
        return analyticsService.insertmany(analytics);
    }


    @GetMapping("/fetch")
    public List<Analytics> fetch() {
        return analyticsService.fetch();
    }


    @GetMapping("/fetchbyid/{id}")
    public Analytics fetchbyid(@PathVariable Integer id) {
        return analyticsService.fetchbyid(id);
    }

    @PutMapping("/update/{id}")
    public Analytics update(
            @PathVariable Integer id,
            @RequestBody Analytics analytics) {
        return analyticsService.update(id, analytics);
    }


    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        return analyticsService.delete(id);
    }
}
