package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.Date;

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

    @Temporal(TemporalType.DATE)
    @Column(name = "contract_start", nullable = false)
    private Date contractStart;

    @Temporal(TemporalType.DATE)
    @Column(name = "contract_end", nullable = false)
    private Date contractEnd;

    @Column(name = "contract_type", nullable = false)
    private String contractType;

    @Column(name = "level", nullable = false)
    private String level;

    @Column(name = "department", nullable = false)
    private String department;

    @Column(name = "recruiter_owner")
    private String recruiterOwner;

    @Temporal(TemporalType.DATE)
    @Column(name = "due_date", nullable = false)
    private Date dueDate;

    @Column(name = "basic_salary", nullable = false)
    private Double basicSalary;

    @Column(name = "notes")
    private String notes;

    @Column(name = "status")
    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id")
    private InterviewSchedule interviewSchedule;

}
