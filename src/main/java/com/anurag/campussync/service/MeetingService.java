package com.anurag.campussync.service;
 
import com.anurag.campussync.entity.Meeting;
import com.anurag.campussync.entity.Project;
import com.anurag.campussync.entity.User;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.MeetingRepository;
import com.anurag.campussync.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
 
@Service
public class MeetingService {
 
    private final MeetingRepository meetingRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;
 
    public MeetingService(MeetingRepository meetingRepository,
                          ProjectRepository projectRepository,
                          NotificationService notificationService) {
        this.meetingRepository = meetingRepository;
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
    }
 
    @Transactional
    public Meeting scheduleMeeting(Long projectId, String title, String agenda,
                                    LocalDateTime meetingDate, Integer durationMinutes,
                                    String location, String meetingLink, User scheduler) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
 
        Meeting meeting = Meeting.builder()
            .title(title).agenda(agenda).meetingDate(meetingDate)
            .durationMinutes(durationMinutes).location(location)
            .meetingLink(meetingLink).project(project)
            .scheduledBy(scheduler).status("SCHEDULED")
            .build();
        Meeting saved = meetingRepository.save(meeting);
 
        String dateStr = meetingDate.format(
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"));
        project.getTeam().getMembers().forEach(member ->
            notificationService.notifyMeetingScheduled(
                member.getUser(), title, dateStr));
        return saved;
    }
 
    @Transactional
    public Meeting updateMeetingMinutes(Long meetingId, String minutes, User updater) {
        Meeting meeting = meetingRepository.findById(meetingId)
            .orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));
        meeting.setMinutesOfMeeting(minutes);
        meeting.setStatus("COMPLETED");
        return meetingRepository.save(meeting);
    }
 
    @Transactional
    public Meeting cancelMeeting(Long meetingId, User canceller) {
        Meeting meeting = meetingRepository.findById(meetingId)
            .orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));
        meeting.setStatus("CANCELLED");
        return meetingRepository.save(meeting);
    }
 
    public List<Meeting> getProjectMeetings(Long projectId) {
        return meetingRepository.findByProjectId(projectId);
    }
 
    public List<Meeting> getUpcomingMeetingsForFaculty(Long facultyId) {
        return meetingRepository.findUpcomingByFacultyId(facultyId, LocalDateTime.now());
    }
 
    public List<Meeting> getUpcomingMeetingsForStudent(Long studentId) {
        return meetingRepository.findUpcomingByStudentId(studentId, LocalDateTime.now());
    }
}