package com.queuewise.controller;

import com.queuewise.entity.ServiceSequence;
import com.queuewise.service.ServiceSequenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/service-sequences")
public class ServiceSequenceController {

    @Autowired
    private ServiceSequenceService serviceSequenceService;

    @PostMapping("/insert")
    public ServiceSequence insert(@RequestBody ServiceSequence serviceSequence) {
        return serviceSequenceService.insert(serviceSequence);
    }

    @PostMapping("/insertmany")
    public List<ServiceSequence> insertmany(@RequestBody List<ServiceSequence> serviceSequences) {
        return serviceSequenceService.insertmany(serviceSequences);
    }

    @GetMapping("/fetch")
    public List<ServiceSequence> fetch() {
        return serviceSequenceService.fetch();
    }

    @GetMapping("/fetch/{id}")
    public ServiceSequence fetchbyid(@PathVariable Long id) {
        return serviceSequenceService.fetchbyid(id);
    }

    @PutMapping("/update/{id}")
    public ServiceSequence update(@PathVariable Long id, @RequestBody ServiceSequence s) {
        return serviceSequenceService.update(id, s);
    }

    @DeleteMapping("/delete/{id}")
    public String deletebyid(@PathVariable Long id) {
        return serviceSequenceService.deletebyid(id);
    }
}
