package com.Team9.frontend.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class PhysicianPageController {
    // TODO: Inject RestClient and implement backend API integration.
    @GetMapping("/physicians")
    public String list() { return "physician/list"; }
}
