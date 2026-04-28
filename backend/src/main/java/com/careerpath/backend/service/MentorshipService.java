package com.careerpath.backend.service;

import com.careerpath.backend.dto.MentorTaskRequest;
import com.careerpath.backend.entity.*;
import com.careerpath.backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Logger;

@Service
public class MentorshipService {

    private static final Logger log = Logger.getLogger(MentorshipService.class.getName());

    private final MentorAssignmentRepository mentorAssignmentRepository;
    private final MentorTaskRepository mentorTaskRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public MentorshipService(MentorAssignmentRepository mentorAssignmentRepository,
                             MentorTaskRepository mentorTaskRepository,
                             UserRepository userRepository, EmailService emailService) {
        this.mentorAssignmentRepository = mentorAssignmentRepository;
        this.mentorTaskRepository = mentorTaskRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @Transactional
    public MentorAssignment assignMentor(Long mentorId, Long studentId) {
        User mentor = userRepository.findById(mentorId)
                .orElseThrow(() -> new RuntimeException("Mentor not found"));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        if (mentor.getRole() != Role.ADMIN) throw new RuntimeException("Only admins can be mentors");
        if (student.getRole() != Role.STUDENT) throw new RuntimeException("Can only mentor students");
        if (mentorAssignmentRepository.existsByMentorIdAndStudentId(mentorId, studentId))
            throw new RuntimeException("Already assigned as mentor to this student");

        MentorAssignment assignment = MentorAssignment.builder()
                .mentor(mentor).student(student).welcomeEmailSent(false).build();
        assignment = mentorAssignmentRepository.save(assignment);

        emailService.sendWelcomeEmail(student.getEmail(), student.getName(), mentor.getName());
        assignment.setWelcomeEmailSent(true);
        mentorAssignmentRepository.save(assignment);

        return assignment;
    }

    public List<MentorAssignment> getMentorAssignments(Long mentorId) {
        return mentorAssignmentRepository.findByMentorId(mentorId);
    }

    public List<MentorAssignment> getStudentMentors(Long studentId) {
        return mentorAssignmentRepository.findByStudentId(studentId);
    }

    @Transactional
    public MentorTask sendTask(Long assignmentId, MentorTaskRequest request) {
        MentorAssignment assignment = mentorAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Mentor assignment not found"));

        MentorTask task = MentorTask.builder()
                .assignment(assignment).title(request.getTitle())
                .description(request.getDescription()).link(request.getLink())
                .completed(false).build();
        task = mentorTaskRepository.save(task);

        User student = assignment.getStudent();
        emailService.sendTaskNotificationEmail(student.getEmail(), student.getName(),
                request.getTitle(), request.getDescription());
        return task;
    }

    public List<MentorTask> getTasks(Long assignmentId) {
        return mentorTaskRepository.findByAssignmentIdOrderByCreatedAtDesc(assignmentId);
    }

    @Transactional
    public MentorTask completeTask(Long taskId) {
        MentorTask task = mentorTaskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setCompleted(true);
        return mentorTaskRepository.save(task);
    }
}
