package pjto.SystemMI.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller("/")
public class AnalystController {

        @GetMapping("/chart")
        public String showChart(Model model) {
            Map<String, Integer> data = Map.of(
                    "Java", 40,
                    "Python", 25,
                    "JavaScript", 20,
                    "C++", 15
            );

            model.addAttribute("chartData", data);
            return "chart";
        }
    }



