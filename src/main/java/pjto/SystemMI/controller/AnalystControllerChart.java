package pjto.SystemMI.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.stereotype.Controller;


import java.util.Map;

@Controller
@RequestMapping("/analyst")
public class AnalystControllerChart {
    //localhost:9090/analyst/page/job
    @GetMapping("/page/job")
    public String comePageJob(Model model) {
        model.addAttribute("tittle", "Analyst Skill");

        model.addAttribute("content", "analyst-job");
        return "home-layout";
    }
}
