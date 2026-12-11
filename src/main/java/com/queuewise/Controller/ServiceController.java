package com.queuewise.Controller;

import com.queuewise.Entity.ServiceEntity;
import com.queuewise.Service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/service")
public class ServiceController {

    @Autowired
    ServiceService serviceService;

    @PostMapping("/insert")
    public ServiceEntity insert(@RequestBody ServiceEntity service) {
        return serviceService.insert(service);
    }

    @PostMapping("/insertmany")
    public List<ServiceEntity> insertmany(
            @RequestBody List<ServiceEntity> services) {

        return serviceService.insertmany(services);
    }

    @GetMapping("/fetch/{id}")
    public ServiceEntity fetch(@PathVariable Long id) {
        return serviceService.fetch(id);
    }

    @GetMapping("/fetchall")
    public List<ServiceEntity> fetchall() {
        return serviceService.fetchall();
    }

    @PutMapping("/update/{id}")
    public ServiceEntity update(
            @PathVariable Long id,
            @RequestBody ServiceEntity service) {

        return serviceService.update(id, service);
    }

    @DeleteMapping("/delete/{id}")
    public ServiceEntity delete(@PathVariable Long id) {

        return serviceService.delete(id);
    }
}