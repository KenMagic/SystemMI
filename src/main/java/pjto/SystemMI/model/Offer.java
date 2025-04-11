package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "offers")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "candidate_name", nullable = false)
    private String candidateName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "position", nullable = false)
    private String position;

    @Column(name = "approver", nullable = false)
    private String approver;

    @Column(name = "interview_info")
    private String interviewInfo;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "contract_start", nullable = false)
    private LocalDate contractStart;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "contract_end", nullable = false)
    private LocalDate contractEnd;

    @Column(name = "contract_type", nullable = false)
    private String contractType;

    @Column(name = "level", nullable = false)
    private String level;

    @Column(name = "department", nullable = false)
    private String department;

    @Column(name = "recruiter_owner")
    private String recruiterOwner;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "basic_salary", nullable = false)
    private Double basicSalary;

    @Column(name = "notes")
    private String notes;

    @Column(name = "status")
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id")
    private InterviewSchedule interviewSchedule;

    @ManyToOne
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;

}
