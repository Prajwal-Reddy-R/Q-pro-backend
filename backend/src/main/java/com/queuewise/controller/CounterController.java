package com.queuewise.controller;

import com.queuewise.entity.Counter;
import com.queuewise.service.CounterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DEVELOPER 2 - Counter CRUD (/counter/*)
 * FRONTEND LINK: Used by dev2-services-counters/api/counterApi.js
 * ALSO USED BY DEV 3: /counter/fetchall fills the counter dropdown on staff dispatch page.
 */
@RestController
@RequestMapping("/counter")
public class CounterController {

    @Autowired
    private CounterService counterService;

    @PostMapping("/insert")
    public Counter insert(@RequestBody Counter counter) {
        return counterService.insert(counter);
    }

    @PostMapping("/insertmany")
    public List<Counter> insertmany(@RequestBody List<Counter> counter) {
        return counterService.insertmany(counter);
    }

    @GetMapping("/fetch/{id}")
    public Counter fetch(@PathVariable Long id) {
        return counterService.fetch(id);
    }

    @GetMapping("/fetchall")
    public List<Counter> fetchall() {
        return counterService.fetchall();
    }

    @PutMapping("/update/{id}")
    public Counter update(@PathVariable Long id, @RequestBody Counter counter) {
        return counterService.update(id, counter);
    }

    @DeleteMapping("/delete/{id}")
    public Counter delete(@PathVariable Long id) {
        return counterService.delete(id);
    }
}
