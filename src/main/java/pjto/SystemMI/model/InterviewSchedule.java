package pjto.SystemMI.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "interview_schedule")
@Getter
@Setter
public class InterviewSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    @Column(name = "interviewer", columnDefinition = "VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
    private String interviewer;
    private String interviewerEmail;
//    @ManyToMany
//    @JoinTable(
//            name = "interview_interviewer",
//            joinColumns = @JoinColumn(name = "interview_id"),
//            inverseJoinColumns = @JoinColumn(name = "interviewer_id")
//    )
//    private List<Skill> interviewers;
    @FutureOrPresent(message = "Ngày phỏng vấn phải là ngày hiện tại hoặc ngày trong tương lai.")
    private LocalDate scheduleDate;
    private LocalTime startTime;  // Start time
    private LocalTime endTime;  // End time
    private String result;
    private String status;
    private String job;
    private String note;
    private String location;
    private String meetingID;
    private String recruiterOwner;
//    @ManyToOne
//    @JoinColumn(name = "recruiter_owner_id")
//    private User recruiterOwner;

    // Many-to-One Candidate
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "candidate_id")
    private Candidate candidate;
}
