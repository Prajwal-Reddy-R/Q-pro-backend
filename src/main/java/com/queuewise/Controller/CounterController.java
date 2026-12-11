package com.queuewise.Controller;
import com.queuewise.Entity.Counter;
import com.queuewise.Service.CounterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/counter")
public class CounterController {

    @Autowired
    CounterService counterService;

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
    public Counter update(@PathVariable Long id,
                          @RequestBody Counter counter) {
        return counterService.update(id, counter);
    }

    @DeleteMapping("/delete/{id}")
    public Counter delete(@PathVariable Long id) {
        return counterService.delete(id);
    }
}
