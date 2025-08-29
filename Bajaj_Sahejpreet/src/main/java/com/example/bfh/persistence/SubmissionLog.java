package com.example.bfh.persistence;


import jakarta.persistence.*;
import java.time.Instant;


@Entity
public class SubmissionLog {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;


private String regNo;
private String question;


@Column(length = 4000)
private String finalQuery;


private String webhookUrl;
private String submissionStatus; // SUCCESS / FAILED
private Instant createdAt = Instant.now();


public SubmissionLog() {}


public SubmissionLog(String regNo, String question, String finalQuery, String webhookUrl, String submissionStatus) {
this.regNo = regNo;
this.question = question;
this.finalQuery = finalQuery;
this.webhookUrl = webhookUrl;
this.submissionStatus = submissionStatus;
}


// getters & setters omitted for brevity
}