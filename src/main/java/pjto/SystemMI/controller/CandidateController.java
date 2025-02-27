package pjto.SystemMI.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.service.SkillServiceIplm;

import java.util.List;

@Controller
@RequestMapping("/Candidate")
public class CandidateController {
    @Autowired
    private SkillServiceIplm skillServiceIplm;

    @GetMapping("/creat")
    public String userPage(Model model) {
       List<Skill>  slist = skillServiceIplm.findAll();
       model.addAttribute("skills", slist);

        model.addAttribute("message", "Welcome create candidate page!");
        return "ceate-candidate"; // Hiển thị trang user.html
    }


}
