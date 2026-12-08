package com.Team9.frontend.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class PatientPageController {
    // TODO: Inject RestClient and implement backend API integration.
    @GetMapping("/patients")
    public String list() { return "patient/list"; }
}
