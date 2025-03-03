package pjto.SystemMI.model;


import jakarta.persistence.*;

import java.util.Date;

@Entity
@Table(name = "Candidates")
public class Candidate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int candidatesID;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false)
    private String resume;

    @Column(nullable = false)
    private String highestLevel;

    @Column()
    private String note;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String phoneNumber;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private Date dateOfBirth;

    @Column(nullable = false)
    private String gender;

    @Column(nullable = false)
    private int yearOfExperience;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String position;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = false, updatable = false)
    private Date timeCreated;


    public Candidate() {
    }

    public Candidate(int candidatesID, String fullName, String address, String resume, String highestLevel, String note, String email, String phoneNumber, Date dateOfBirth, String gender, int yearOfExperience, String status, String position, Date timeCreated) {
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
    }

    public int getCandidatesID() {
        return candidatesID;
    }

    public void setCandidatesID(int candidatesID) {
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
                '}';
    }
}
