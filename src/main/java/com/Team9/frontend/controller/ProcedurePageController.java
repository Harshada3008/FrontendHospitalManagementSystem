package com.Team9.frontend.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class ProcedurePageController {
    // TODO: Inject RestClient and implement backend API integration.
    @GetMapping("/procedures")
    public String list() { return "procedure/list"; }
}
