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
                "Pass", 39,
                "Fail", 22,
                "Waiting", 17

        );
    }

    @GetMapping("/chart-data-offer")
    public Map<String, Integer> getChartDataOffer() {
        return Map.of(
                "Acceptable", 25,
                "Unacceptable", 14

        );
    }

}