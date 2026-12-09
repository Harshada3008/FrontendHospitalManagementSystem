package com.Team9.frontend.controller;

import java.util.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Pages of the Department module. All data comes from the backend REST API (/api/departments).
@Controller
@RequestMapping("/departments")
public class DepartmentPageController {
    private static final String API = "/api/departments";
    private static final int PAGE_SIZE = 4;     // the Master Table shows 4 records per page
    private static final ParameterizedTypeReference<Map<String, Object>> MAP = new ParameterizedTypeReference<>() {};
    private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST = new ParameterizedTypeReference<>() {};

    private final RestClient client;

    public DepartmentPageController(RestClient client) {
        this.client = client;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        if (page < 1) {
            return "redirect:/departments";
        }
        model.addAllAttributes(Map.of("keyword", keyword, "page", page, "size", PAGE_SIZE,
                "rows", List.of(), "totalPages", 0, "totalRecords", 0, "next", false));
        try {
            Map<String, Object> data = client.get()
                    .uri(b -> b.path(API + "/search").queryParam("keyword", keyword).queryParam("page", page).build())
                    .retrieve().body(MAP);
            if (data != null) {
                int totalPages = data.get("totalPages") instanceof Number n ? n.intValue() : 0;
                model.addAttribute("rows", data.get("content"));
                model.addAttribute("totalPages", totalPages);
                model.addAttribute("totalRecords", data.get("totalRecords"));
                model.addAttribute("next", page < totalPages);
            }
        } catch (RestClientException ex) {
            model.addAttribute("error", "Unable to load departments.");
        }
        return "department/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        return form(model, "department/add", Map.of(), null);
    }

    @PostMapping("/add")
    public String add(@RequestParam(defaultValue = "") String name,
                      @RequestParam(required = false) Integer headId,
                      Model model) {
        try {
            client.post().uri(API).body(body(name, headId)).retrieve().toBodilessEntity();
            return "redirect:/departments";
        } catch (RestClientException ex) {
            return form(model, "department/add", body(name, headId), message(ex, "Add failed. Check the name and head physician."));
        }
    }

    @GetMapping("/update")
    public String updateForm(@RequestParam Integer id, Model model) {
        try {
            Map<String, Object> department = client.get().uri(API + "/{id}", id).retrieve().body(MAP);
            return form(model, "department/update", department, null);
        } catch (RestClientException ex) {
            return form(model, "department/update", Map.of(), message(ex, "Unable to load department."));
        }
    }

    @PostMapping("/update")
    public String update(@RequestParam Integer id,
                         @RequestParam(defaultValue = "") String name,
                         @RequestParam(required = false) Integer headId,
                         Model model) {
        try {
            client.put().uri(API + "/{id}", id).body(body(name, headId)).retrieve().toBodilessEntity();
            return "redirect:/departments";
        } catch (RestClientException ex) {
            Map<String, Object> entered = body(name, headId);   // keep what the user typed
            entered.put("departmentId", id);
            return form(model, "department/update", entered, message(ex, "Update failed. Check the name and head physician."));
        }
    }

    @GetMapping("/view")
    public String view(@RequestParam Integer id, Model model) {
        try {
            model.addAttribute("details", client.get().uri(API + "/{id}/view", id).retrieve().body(MAP));
        } catch (RestClientException ex) {
            model.addAttribute("error", message(ex, "Unable to load department details."));
        }
        return "department/view";
    }

    // Shows the Add / Update form: the record, an optional error, and the head physician dropdown.
    private String form(Model model, String view, Map<String, Object> record, String error) {
        model.addAttribute("record", record);
        if (error != null) {
            model.addAttribute("error", error);
        }
        try {
            model.addAttribute("heads", client.get().uri(API + "/heads").retrieve().body(LIST));
        } catch (RestClientException ex) {
            model.addAttribute("heads", List.of());
            model.addAttribute("error", error != null ? error : "Unable to load head physicians.");
        }
        return view;
    }

    // JSON sent to the backend (headId can be null, so a HashMap is used)
    private Map<String, Object> body(String name, Integer headId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("headId", headId);
        return body;
    }

    // Error text to show: the backend's own message when it sent one
    private String message(RestClientException ex, String fallback) {
        if (ex instanceof RestClientResponseException response) {
            try {
                Object text = response.getResponseBodyAs(Map.class).get("message");
                if (text != null && !text.toString().isBlank()) {
                    return text.toString();
                }
            } catch (RuntimeException ignored) {
                // the backend did not send JSON: use the fallback text
            }
            return fallback;
        }
        return "Unable to reach backend service.";
    }

    // A missing or wrong id / page in the address goes back to the Master Table
    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    public String invalidParameter() {
        return "redirect:/departments";
    }
}
