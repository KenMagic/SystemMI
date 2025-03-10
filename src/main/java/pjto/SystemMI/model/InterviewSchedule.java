package pjto.SystemMI.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "interview_schedule")
@Getter
@Setter

public class InterviewSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String candidateName;
    private String interviewer;
    private LocalDate scheduleDate;  // Lưu ngày
    private LocalTime startTime;  // Giờ bắt đầu
    private LocalTime endTime;  // Giờ kết thúc
    private String result;
    private String status = "New"; // Giá trị mặc định
    private String job;
    private String note;
    private String location;
    private String meetingID;
    private String recruiterOwner;
}

