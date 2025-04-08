package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Setter
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Entity
@Table(name = "job")
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private LocalDate createdDate;

    private LocalDate lastUpdatedDate;

    private Long postedBy;

    private String title;

    private String salaryRange;

    private String level;

    private String workingAddress;

    private String status;
    @ManyToMany
    @JoinTable(
            name = "job_skill",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills;
    @Transient
    private List<Skill> transientSkills; // Temporary list for response

    public List<Skill> getTransientSkills() {
        return transientSkills;
    }

    public void setTransientSkills(List<Skill> transientSkills) {
        this.transientSkills = transientSkills;
    }

    @ManyToMany
    @JoinTable(
            name = "job_benefit",
            joinColumns = @JoinColumn(name = "job_id"),
            inverseJoinColumns = @JoinColumn(name = "benefit_id")
    )
    private List<Benefit> benefits;

    @Transient
    private List<Benefit> transientBenefits; // Temporary list for response

    public List<Benefit> getTransientBenefits() {
        return transientBenefits;
    }

    public void setTransientBenefits(List<Benefit> transientBenefits) {
        this.transientBenefits = transientBenefits;
    }


    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL)
    private List<Candidate> candidates;

    public String checkJob() {
        StringBuilder errors = new StringBuilder();

        if (title == null || title.trim().isEmpty()) {
            errors.append("Title is required. ");
        }

        if (description == null || description.trim().isEmpty()) {
            errors.append("Description is required. ");
        }

        if (startDate == null) {
            errors.append("Start date is required. ");
        }

        if (endDate == null) {
            errors.append("End date is required. ");
        }


        if (level == null || level.trim().isEmpty()) {
            errors.append("Level is required. ");
        }

        if (workingAddress == null || workingAddress.trim().isEmpty()) {
            errors.append("Working address is required. ");
        }

        if (skills == null || skills.isEmpty()) {
            errors.append("At least one skill is required. ");
        }

        if (salaryRange == null || !salaryRange.matches("^\\d+ VND(?: - \\d+ VND)?$")) {
            errors.append("Salary range must be in format 'X VND' or 'X VND - Y VND' with no comma.");
        }

        return errors.toString().trim();
    }



}