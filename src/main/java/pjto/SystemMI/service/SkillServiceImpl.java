package pjto.SystemMI.service;

import org.springframework.stereotype.Service;
import pjto.SystemMI.model.Skill;
import pjto.SystemMI.repository.SkillRepository;
import java.util.List;
@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public List<Skill> findAll() {
        return skillRepository.findAll();
    }
}
