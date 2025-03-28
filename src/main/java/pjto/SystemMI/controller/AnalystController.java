package pjto.SystemMI.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

@Controller
@RequestMapping("/analyst")
public class AnalystController {

    @GetMapping("/chart-test")
    public String showChart(Model model) {


        model.addAttribute("content", "chart");
        return "home-layout";
    }

    @GetMapping("/api/ai")
    public String apiAI(Model model) {

        model.addAttribute("content", "testAI");
        return "home-layout";
    }
    @GetMapping("/page/job")
    public String comePageJob(Model model) {
        model.addAttribute("tittle", "Analyst Skill");

        model.addAttribute("content", "analyst-job");
        return "home-layout";
    }

    @GetMapping("/page")
    public String comePage(Model model) {
       model.addAttribute("tittle", "Analyst");

        model.addAttribute("content", "analyst-page");
        return "home-layout";
    }
}








