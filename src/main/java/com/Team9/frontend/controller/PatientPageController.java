package com.Team9.frontend.controller;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.core.ParameterizedTypeReference;
@Controller
@RequestMapping("/patients")
public class PatientPageController {
    private static final String API = "/api/patients";
    private final RestClient client;
    public PatientPageController(RestClient client) { this.client = client; }
    @GetMapping
    public String list(@RequestParam(defaultValue="") String keyword, @RequestParam(defaultValue="1") int page, Model model) {
        if (page < 1) return "redirect:/patients";
        model.addAttribute("keyword", keyword); model.addAttribute("page", page);
        model.addAttribute("rows", List.of()); model.addAttribute("next", false);
        try {
            Map<String,Object> data = client.get().uri(b -> b.path(API).queryParam("keyword", keyword).queryParam("page", page).queryParam("size", 5).build()).retrieve().body(new ParameterizedTypeReference<Map<String,Object>>() {});
            Object rows = data.get("patients");
            boolean next = Boolean.TRUE.equals(data.get("hasNext"));
            model.addAttribute("rows", rows); model.addAttribute("next", next);
        } catch (RestClientException ex) { model.addAttribute("error", "Unable to load records from backend."); }
        physicians(model);
        return "patient/list";
    }
    private void physicians(Model model) {
        List<Map<String,Object>> choices = new ArrayList<>();
        model.addAttribute("physicians", choices);
        try {
            for (int page = 1; ; page++) {
                Map<String,Object> data = read(API.replace("patients", "physicians") + "?page=" + page);
                for (Object item : (List<?>) data.get("physicians")) {
                    if (item instanceof Map<?,?> row) choices.add(Map.of("employeeId", row.get("employeeId"), "name", row.get("name")));
                }
                if (!Boolean.TRUE.equals(data.get("hasNext"))) break;
            }
        } catch (RestClientException ex) { model.addAttribute("physicianError", "Unable to load physician choices. Retry before saving."); }
    }
    private Map<String,Object> read(String url) { return client.get().uri(url).retrieve().body(new ParameterizedTypeReference<Map<String,Object>>() {}); }
    @PostMapping("/add") public String add(@RequestParam Map<String,String> form, Model model) {
        try { Map<String,Object> body = new LinkedHashMap<>();
        body.put("name", form.get("name"));
        body.put("address", form.get("address"));
        body.put("phone", form.get("phone"));
        body.put("insuranceId", Integer.valueOf(form.get("insuranceId")));
        body.put("pcp", Integer.valueOf(form.get("pcp")));
        body.put("ssn", Integer.valueOf(form.get("ssn")));

            client.post().uri(API).body(body).retrieve().toBodilessEntity(); return "redirect:/patients";
        } catch (RestClientException | IllegalArgumentException ex) { model.addAttribute("error", "Add failed. Check input and backend availability; retry if a generated key collided."); return list("", 1, model); }
    }
    @GetMapping("/selected")
    @ResponseBody
    public Map<String,Object> selected(@RequestParam int id) { return read(API + "/" + id); }
    @PostMapping("/update") public String update(@RequestParam int id, @RequestParam Map<String,String> form, Model model) {
        try { Map<String,Object> body = new LinkedHashMap<>();
        body.put("name", form.get("name"));
        body.put("address", form.get("address"));
        body.put("phone", form.get("phone"));
        body.put("insuranceId", Integer.valueOf(form.get("insuranceId")));
        body.put("pcp", Integer.valueOf(form.get("pcp")));

            client.put().uri(API + "/" + id).body(body).retrieve().toBodilessEntity(); return "redirect:/patients";
        } catch (RestClientException | IllegalArgumentException ex) { model.addAttribute("error", "Update failed. Check input and backend availability."); model.addAttribute("id", id); return list("", 1, model); }
    }
    @GetMapping("/view") public String view(@RequestParam int id, Model model) {
        try { Map<String,Object> record = read(API + "/" + id); model.addAttribute("record", record); model.addAttribute("details", read(API + "/" + id + "/associations")); } catch (RestClientException ex) { model.addAttribute("error", "Unable to load associated records."); }
        return "patient/view";
    }
}
