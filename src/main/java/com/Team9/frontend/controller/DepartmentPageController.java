package com.Team9.frontend.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class DepartmentPageController {
    // TODO: Inject RestClient and implement backend API integration.
    @GetMapping("/departments")
    public String list() { return "department/list"; }
}
