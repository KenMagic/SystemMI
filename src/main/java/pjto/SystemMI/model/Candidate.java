package pjto.SystemMI.model;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import pjto.SystemMI.validation.UniqueEmail;
import pjto.SystemMI.validation.UniquePhone;
import pjto.SystemMI.validation.WorkAge;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "Candidates")
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long candidatesID;

    @Column(nullable = false)
    @NotNull(message = "Full name required")
    private String fullName;

    @Column(nullable = false)
    @NotBlank(message = "Address is required")
    private String address;

    @Column(nullable = false)
    private String resume;

    @Column(nullable = false)
    @NotBlank(message = "Highest level is required")
    private String highestLevel;

    @Column()
    private String note;

    @Column(nullable = false, unique = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @UniqueEmail
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10,15}$", message = "Phone number must be 10-15 digits")
    @UniquePhone
    private String phoneNumber;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    @NotNull(message = "Date of Birth is required")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "Date of Birth must be in the past")
    @WorkAge
    private Date dateOfBirth;

    @Column(nullable = false)
    @NotBlank(message = "Gender is required")
    private String gender;

    @Column(nullable = false)
    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Experience must be at least 0 years")
    private int yearOfExperience;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    @NotBlank(message = "Position is required")
    private String position;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false, updatable = false)
    private Date timeCreated;

    @Column()
    private String ownerHr;

    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL)
    private List<CandidateSkill> skills;


    public Candidate() {
    }

    public Candidate(long candidatesID, String fullName, String address, String resume, String highestLevel, String note, String email, String phoneNumber, Date dateOfBirth, String gender, int yearOfExperience, String status, String position, Date timeCreated, String ownerHr, List<CandidateSkill> skills) {
        this.candidatesID = candidatesID;
        this.fullName = fullName;
        this.address = address;
        this.resume = resume;
        this.highestLevel = highestLevel;
        this.note = note;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.yearOfExperience = yearOfExperience;
        this.status = status;
        this.position = position;
        this.timeCreated = timeCreated;
        this.ownerHr = ownerHr;
        this.skills = skills;
    }

    public long getCandidatesID() {
        return candidatesID;
    }

    public void setCandidatesID(long candidatesID) {
        this.candidatesID = candidatesID;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getResume() {
        return resume;
    }

    public void setResume(String resume) {
        this.resume = resume;
    }

    public String getHighestLevel() {
        return highestLevel;
    }

    public void setHighestLevel(String highestLevel) {
        this.highestLevel = highestLevel;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public int getYearOfExperience() {
        return yearOfExperience;
    }

    public void setYearOfExperience(int yearOfExperience) {
        this.yearOfExperience = yearOfExperience;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Date getTimeCreated() {
        return timeCreated;
    }

    public void setTimeCreated(Date timeCreated) {
        this.timeCreated = timeCreated;
    }

    public String getOwnerHr() {
        return ownerHr;
    }

    public void setOwnerHr(String ownerHr) {
        this.ownerHr = ownerHr;
    }

    public List<CandidateSkill> getSkills() {
        return skills;
    }

    public void setSkills(List<CandidateSkill> skills) {
        this.skills = skills;
    }

    @Override
    public String toString() {
        return "Candidate{" +
                "candidatesID=" + candidatesID +
                ", fullName='" + fullName + '\'' +
                ", address='" + address + '\'' +
                ", resume='" + resume + '\'' +
                ", highestLevel='" + highestLevel + '\'' +
                ", note='" + note + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", gender='" + gender + '\'' +
                ", yearOfExperience=" + yearOfExperience +
                ", status='" + status + '\'' +
                ", position='" + position + '\'' +
                ", timeCreated=" + timeCreated +
                ", ownerHr='" + ownerHr + '\'' +
                ", skills=" + skills +
                '}';
    }

    @OneToMany(mappedBy = "candidate", cascade = CascadeType.ALL)  // mappedBy phải trùng với tên thuộc tính trong InterviewSchedule
    private List<InterviewSchedule> interviewSchedules;

    @ManyToOne
    @JoinColumn(name="id")
    private Job job;

    public List<InterviewSchedule> getInterviewSchedules() {
        return interviewSchedules;
    }

    public Job getJob() {
        return job;
    }
}
