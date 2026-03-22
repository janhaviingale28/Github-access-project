package com.example.githubreport;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class GithubController {

    @Autowired
    private GithubService service;

    @GetMapping("/access-report")
    public Map<String, List<String>> getAccessReport() {
        return service.getAccessReport();
    }
}