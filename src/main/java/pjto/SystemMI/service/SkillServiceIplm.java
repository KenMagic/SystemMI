package pjto.SystemMI.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.SkillRepository;
import java.util.List;
@Service
public class SkillServiceIplm implements SkillService {

    @Autowired
    private SkillRepository skillRepository;

    @Override
    public List<Skill> findAll() {
        return skillRepository.findAll();
    }
}
