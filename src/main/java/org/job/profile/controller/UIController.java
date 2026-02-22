package org.job.profile.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui")
public class UIController {
    @GetMapping
    public String home() {
        return "index";
    }

    @GetMapping("/companies")
    public String companiesPage() {
        return "companies";
    }

    @GetMapping("/jobs")
    public String jobsPage() {
        return "jobs";
    }

    @GetMapping("/search")
    public String searchPage() {
        return "search";
    }

    @GetMapping("/sync")
    public String syncPage() {
        return "sync";
    }

    @GetMapping("/match")
    public String matchPage() {
        return "match";
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile";
    }
}
