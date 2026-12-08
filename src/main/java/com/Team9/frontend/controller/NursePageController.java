package com.Team9.frontend.controller;

import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.core.ParameterizedTypeReference;

@Controller
@RequestMapping("/nurses")
public class NursePageController {

    private final RestClient client;
    private static final String API = "/api/nurses";

    public NursePageController(RestClient client) {
        this.client = client;
    }

    // Master Table, Search and Pagination
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        if (page < 1) return "redirect:/nurses";

        model.addAttribute("keyword", keyword);
        model.addAttribute("page", page);
        model.addAttribute("rows", List.of());
        model.addAttribute("next", false);

        try {
            var rows = getRecords(keyword, page);

            model.addAttribute("rows", rows);
            model.addAttribute("next",
                    rows.size() == 10 &&
                            !getRecords(keyword, page + 1).isEmpty());

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to load nurses.");
        }

        return "nurse/list";
    }

    // Add Nurse
    @PostMapping("/add")
    public String add(@RequestParam String name,
                      @RequestParam String position,
                      @RequestParam boolean registered,
                      @RequestParam int ssn,
                      Model model) {

        try {
            client.post().uri(API)
                    .body(Map.of(
                            "name", name,
                            "position", position,
                            "registered", registered,
                            "ssn", ssn))
                    .retrieve().toBodilessEntity();

            return "redirect:/nurses";

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to add nurse.");
            return list("", 1, model);
        }
    }

    // Update Nurse
    @PostMapping("/update")
    public String update(@RequestParam int id,
                         @RequestParam String name,
                         @RequestParam String position,
                         @RequestParam boolean registered,
                         Model model) {

        try {
            client.put().uri(API + "/" + id)
                    .body(Map.of(
                            "name", name,
                            "position", position,
                            "registered", registered))
                    .retrieve().toBodilessEntity();

            return "redirect:/nurses";

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to update nurse.");
            return list("", 1, model);
        }
    }

    // View Associated Tables
    @GetMapping("/view")
    public String view(@RequestParam int id, Model model) {

        try {
            model.addAttribute("record", read(API + "/" + id));

            model.addAttribute("details",
                    read(API + "/" + id + "/associations"));

        } catch (RestClientException e) {
            model.addAttribute("error", "Unable to load details.");
        }

        return "nurse/view";
    }

    // Fetch Nurse Records
    private List<Map<String, Object>> getRecords(
            String keyword, int page) {

        return client.get()
                .uri(b -> b.path(API)
                        .queryParam("keyword", keyword)
                        .queryParam("page", page)
                        .queryParam("size", 10)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    // Fetch Single Record and Associated Details
    private Map<String, Object> read(String url) {

        return client.get().uri(url)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}