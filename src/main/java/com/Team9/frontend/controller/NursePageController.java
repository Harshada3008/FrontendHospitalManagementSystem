package com.Team9.frontend.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class NursePageController {
    // TODO: Inject RestClient and implement backend API integration.
    @GetMapping("/nurses")
    public String list() { return "nurse/list"; }
}
