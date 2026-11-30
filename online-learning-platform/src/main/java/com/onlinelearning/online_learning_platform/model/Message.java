
package com.onlinelearning.online_learning_platform.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {

    // Unique database ID for each message.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email address of the person sending the message.
    // The controller gets this from the logged-in account.
    private String senderEmail;

    // Email address of the intended recipient.
    @NotBlank(message = "Recipient email is required.")
    @Email(message = "Please enter a valid recipient email.")
    private String recipientEmail;

    // Subject of the message.
    @NotBlank(message = "Subject is required.")
    @Size(max = 150, message = "Subject cannot exceed 150 characters.")
    private String subject;

    // Main message content.
    @NotBlank(message = "Please enter a message.")
    @Size(max = 2000, message = "Message cannot exceed 2000 characters.")
    @Column(length = 2000)
    private String content;

    // Date and time when the message was created.
    private LocalDateTime sentAt;

    // Empty constructor required by JPA.
    public Message() {
    }

    // Automatically record the date and time before saving.
    @PrePersist
    public void setSentAt() {
        if (sentAt == null) {
            sentAt = LocalDateTime.now();
        }
    }

    // Getters and setters.
    public Long getId() {
        return id;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
