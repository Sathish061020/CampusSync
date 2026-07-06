package com.anurag.campussync.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "meetings")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String agenda;

    @Column(name = "meeting_date", nullable = false)
    private LocalDateTime meetingDate;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Column(name = "location", length = 200)
    private String location;

    @Column(name = "meeting_link", length = 300)
    private String meetingLink;

    @Column(name = "minutes_of_meeting", columnDefinition = "TEXT")
    private String minutesOfMeeting;

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "SCHEDULED";  // SCHEDULED, COMPLETED, CANCELLED

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scheduled_by", nullable = false)
    private User scheduledBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}