package com.anurag.campussync.service;
 
import com.anurag.campussync.dto.request.TeamRequest;
import com.anurag.campussync.entity.*;
import com.anurag.campussync.enums.NotificationType;
import com.anurag.campussync.enums.Role;
import com.anurag.campussync.exception.BadRequestException;
import com.anurag.campussync.exception.ResourceNotFoundException;
import com.anurag.campussync.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.List;
import java.util.Random;
 
@Service
public class TeamService {
 
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final SectionRepository sectionRepository;
    private final ActivityLogService activityLogService;
    private final NotificationService notificationService;
 
    public TeamService(TeamRepository teamRepository,
                       TeamMemberRepository teamMemberRepository,
                       UserRepository userRepository,
                       SectionRepository sectionRepository,
                       ActivityLogService activityLogService,
                       NotificationService notificationService) {
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.userRepository = userRepository;
        this.sectionRepository = sectionRepository;
        this.activityLogService = activityLogService;
        this.notificationService = notificationService;
    }
 
    @Transactional
    public Team createTeam(TeamRequest request, User leader) {
        if (leader.getSection() == null)
            throw new BadRequestException("You must be assigned to a section to create a team");
 
        List<Team> existing = teamRepository.findTeamsByMemberId(leader.getId());
        if (!existing.isEmpty())
            throw new BadRequestException("You are already a member of a team");
 
        Section section = sectionRepository.findById(leader.getSection().getId())
            .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
 
        User facultyGuide = null;
        if (request.getFacultyGuideId() != null) {
            facultyGuide = userRepository.findById(request.getFacultyGuideId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));
            if (facultyGuide.getRole() != Role.FACULTY)
                throw new BadRequestException("Selected user is not a faculty member");
        }
 
        Team team = Team.builder()
            .name(request.getName())
            .leader(leader).section(section)
            .facultyGuide(facultyGuide)
            .inviteCode(generateInviteCode())
            .isActive(true)
            .build();
        Team saved = teamRepository.save(team);
 
        TeamMember leaderMember = TeamMember.builder()
            .team(saved).user(leader)
            .roleInTeam("LEADER").status("ACTIVE")
            .build();
        teamMemberRepository.save(leaderMember);
 
        activityLogService.log(leader, "TEAM_CREATED",
            "Team created: " + request.getName(), "Team", saved.getId());
        return saved;
    }
 
    @Transactional
    public Team joinTeam(String inviteCode, User student) {
        Team team = teamRepository.findByInviteCode(inviteCode)
            .orElseThrow(() -> new BadRequestException("Invalid invite code"));
        if (!team.getIsActive())
            throw new BadRequestException("This team is no longer active");
        if (student.getSection() == null
                || !team.getSection().getId().equals(student.getSection().getId()))
            throw new BadRequestException("You can only join teams in your own section");
 
        List<Team> existing = teamRepository.findTeamsByMemberId(student.getId());
        if (!existing.isEmpty())
            throw new BadRequestException("You are already a member of a team");
 
        long currentSize = teamMemberRepository.countActiveMembers(team.getId());
        int maxSize = team.getSection().getMaxTeamSize();
        if (currentSize >= maxSize)
            throw new BadRequestException("Team is full (max " + maxSize + " members)");
 
        if (teamMemberRepository.existsByTeamIdAndUserId(team.getId(), student.getId()))
            throw new BadRequestException("You are already in this team");
 
        TeamMember member = TeamMember.builder()
            .team(team).user(student)
            .roleInTeam("MEMBER").status("ACTIVE")
            .build();
        teamMemberRepository.save(member);
 
        notificationService.createNotification(team.getLeader(),
            "New Member Joined",
            student.getName() + " has joined your team '" + team.getName() + "'",
            NotificationType.TEAM_INVITATION, "/team");
        activityLogService.log(student, "TEAM_JOINED",
            "Joined team: " + team.getName(), "Team", team.getId());
        return team;
    }
 
    public Team getTeamById(Long id) {
        return teamRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
    }
 
    public List<Team> getTeamsBySection(Long sectionId) {
        return teamRepository.findBySectionId(sectionId);
    }
 
    public List<Team> getTeamsByFaculty(Long facultyId) {
        return teamRepository.findByFacultyGuideId(facultyId);
    }
 
    public List<Team> getTeamsByMember(Long userId) {
        return teamRepository.findTeamsByMemberId(userId);
    }
 
    @Transactional
    public void assignFacultyGuide(Long teamId, Long facultyId, User assigner) {
        Team team = getTeamById(teamId);
        User faculty = userRepository.findById(facultyId)
            .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));
        if (faculty.getRole() != Role.FACULTY)
            throw new BadRequestException("User is not a faculty member");
        team.setFacultyGuide(faculty);
        teamRepository.save(team);
        notificationService.createNotification(faculty, "Team Assigned",
            "You have been assigned as faculty guide for team '" + team.getName() + "'",
            NotificationType.GENERAL, "/faculty/teams");
        activityLogService.log(assigner, "FACULTY_ASSIGNED",
            "Faculty " + faculty.getName() + " assigned to team " + team.getName(),
            "Team", teamId);
    }
 
    @Transactional
    public void removeMember(Long teamId, Long userId, User remover) {
        TeamMember member = teamMemberRepository.findByTeamIdAndUserId(teamId, userId)
            .orElseThrow(() -> new ResourceNotFoundException("Member not found in team"));
        if ("LEADER".equals(member.getRoleInTeam()))
            throw new BadRequestException("Cannot remove the team leader");
        member.setStatus("REMOVED");
        teamMemberRepository.save(member);
    }
 
    private String generateInviteCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code;
        do {
            code = new StringBuilder();
            for (int i = 0; i < 8; i++)
                code.append(chars.charAt(random.nextInt(chars.length())));
        } while (teamRepository.findByInviteCode(code.toString()).isPresent());
        return code.toString();
    }
}
 