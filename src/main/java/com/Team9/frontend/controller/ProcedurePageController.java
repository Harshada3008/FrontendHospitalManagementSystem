package com.Team9.frontend.controller;
import java.util.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.core.ParameterizedTypeReference;
@Controller
@RequestMapping("/procedures")
public class ProcedurePageController {
    private static final String API = "/api/procedures";
    private final RestClient client;
    public ProcedurePageController(RestClient client) { this.client = client; }
    @GetMapping
    public String list(@RequestParam(defaultValue="") String keyword, @RequestParam(defaultValue="1") int page, Model model) {
        if (page < 1) return "redirect:/procedures";
        model.addAttribute("keyword", keyword); model.addAttribute("page", page);
        model.addAttribute("rows", List.of()); model.addAttribute("next", false);
        try {
            Map<String,Object> data = client.get().uri(b -> b.path(API).queryParam("keyword", keyword).queryParam("page", page-1).build()).retrieve().body(new ParameterizedTypeReference<Map<String,Object>>() {});
            Object rows = data.get("content");
            boolean next = !Boolean.TRUE.equals(data.get("last"));
            model.addAttribute("rows", rows); model.addAttribute("next", next);
        } catch (RestClientException ex) { model.addAttribute("error", "Unable to load records from backend."); }
        return "procedure/list";
    }
    private Map<String,Object> read(String url) { return client.get().uri(url).retrieve().body(new ParameterizedTypeReference<Map<String,Object>>() {}); }
    @PostMapping("/add") public String add(@RequestParam Map<String,String> form, Model model) {
        try { Map<String,Object> body = new LinkedHashMap<>();
        body.put("name", form.get("name"));
        body.put("cost", Float.valueOf(form.get("cost")));
        body.put("code", java.util.concurrent.ThreadLocalRandom.current().nextInt(100000, 1000000000));
            client.post().uri(API).body(body).retrieve().toBodilessEntity(); return "redirect:/procedures";
        } catch (RestClientException | IllegalArgumentException ex) { model.addAttribute("error", "Add failed. Check input and backend availability; retry if a generated key collided."); return list("", 1, model); }
    }
    @GetMapping("/selected")
    @ResponseBody
    public Map<String,Object> selected(@RequestParam int id) { return read(API + "/" + id); }
    @PostMapping("/update") public String update(@RequestParam int id, @RequestParam Map<String,String> form, Model model) {
        try { Map<String,Object> body = new LinkedHashMap<>();
        body.put("name", form.get("name"));
        body.put("cost", Float.valueOf(form.get("cost")));
        body.put("code", id);
            client.put().uri(API + "/" + id).body(body).retrieve().toBodilessEntity(); return "redirect:/procedures";
        } catch (RestClientException | IllegalArgumentException ex) { model.addAttribute("error", "Update failed. Check input and backend availability."); model.addAttribute("id", id); return list("", 1, model); }
    }
    @GetMapping("/view") public String view(@RequestParam int id, Model model) {
        try { Map<String,Object> record = read(API + "/" + id); model.addAttribute("record", record); Map<String,Object> details = new LinkedHashMap<>();
            for (String suffix : List.of("physicians", "undergoes")) details.put(suffix, client.get().uri(API + "/" + id + "/" + suffix).retrieve().body(new ParameterizedTypeReference<List<Map<String,Object>>>() {}));
            model.addAttribute("details", details); } catch (RestClientException ex) { model.addAttribute("error", "Unable to load associated records."); }
        return "procedure/view";
    }
}
