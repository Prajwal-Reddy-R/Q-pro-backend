package com.queuewise.Controller;

import com.queuewise.Entity.ServiceEdge;
import com.queuewise.Service.ServiceEdgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/serviceedge")
public class ServiceEdgeController {

    @Autowired
    ServiceEdgeService serviceEdgeService;

    @PostMapping("/insert")
    public ServiceEdge insert(
            @RequestBody ServiceEdge serviceEdge) {

        return serviceEdgeService.insert(serviceEdge);
    }

    @PostMapping("/insertmany")
    public List<ServiceEdge> insertmany(
            @RequestBody List<ServiceEdge> serviceEdges) {

        return serviceEdgeService.insertmany(serviceEdges);
    }

    @GetMapping("/fetch/{id}")
    public ServiceEdge fetch(@PathVariable Long id) {

        return serviceEdgeService.fetch(id);
    }

    @GetMapping("/fetchall")
    public List<ServiceEdge> fetchall() {

        return serviceEdgeService.fetchall();
    }

    @PutMapping("/update/{id}")
    public ServiceEdge update(
            @PathVariable Long id,
            @RequestBody ServiceEdge serviceEdge) {

        return serviceEdgeService.update(id, serviceEdge);
    }

    @DeleteMapping("/delete/{id}")
    public ServiceEdge delete(@PathVariable Long id) {

        return serviceEdgeService.delete(id);
    }
}