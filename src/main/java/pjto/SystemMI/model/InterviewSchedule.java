package pjto.SystemMI.model;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "interview_schedule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InterviewSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    @Column(name="candidate_name", columnDefinition = "NVARCHAR(255)")
    private String candidateName;

    private String interviewer;
    private LocalDateTime schedule;
    private String result;
    private String status;
    private String job;

    public InterviewSchedule(String title, String candidateName, String interviewer, LocalDateTime schedule, String result, String status, String job) {
        this.title = title;
        this.candidateName = candidateName;
        this.interviewer = interviewer;
        this.schedule = schedule;
        this.result = result;
        this.status = status;
        this.job = job;
    }
}
