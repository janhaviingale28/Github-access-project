package com.example.githubreport.controller;

import com.example.githubreport.service.GitHubService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ReportController {

    private final GitHubService service;

    public ReportController(GitHubService service) {
        this.service = service;
    }

    @GetMapping("/report")
    public Map<String, List<String>> getReport() {
        return service.generateReport();
    }
}
