package com.queuewise.controller;

import com.queuewise.entity.ServiceEntity;
import com.queuewise.service.ServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DEVELOPER 2 - Service Catalog CRUD (/service/*)
 * FRONTEND LINK: Used by dev2-services-counters/api/serviceApi.js
 * ALSO USED BY DEV 3: /service/fetchall fills the service dropdown on booking & staff pages.
 */
@RestController
@RequestMapping("/service")
public class ServiceController {

    @Autowired
    private ServiceService serviceService;

    @PostMapping("/insert")
    public ServiceEntity insert(@RequestBody ServiceEntity service) {
        return serviceService.insert(service);
    }

    @PostMapping("/insertmany")
    public List<ServiceEntity> insertmany(@RequestBody List<ServiceEntity> services) {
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
    public ServiceEntity update(@PathVariable Long id, @RequestBody ServiceEntity service) {
        return serviceService.update(id, service);
    }

    @DeleteMapping("/delete/{id}")
    public ServiceEntity delete(@PathVariable Long id) {
        return serviceService.delete(id);
    }
}
