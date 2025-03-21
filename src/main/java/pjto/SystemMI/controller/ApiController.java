package pjto.SystemMI.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
@RestController
@RequestMapping("/api")
public class ApiController {

 // Tạo endpoint REST API chung

    @GetMapping("/chart-data")
    public Map<String, Integer> getChartData() {
        return Map.of(
                "Java", 40,
                "Python", 25,
                "JavaScript", 20,
                "C++", 20
        );
    }
}