package com.interviewer.interview.service;

import com.interviewer.common.exception.BadRequestException;
import com.interviewer.common.exception.ErrorCode;
import com.interviewer.common.exception.ResourceNotFoundException;
import com.interviewer.interview.dto.StartSessionRequest;
import com.interviewer.interview.dto.StartSessionResponse;
import com.interviewer.interview.entity.InterviewSessionEntity;
import com.interviewer.interview.repository.InterviewSessionRepository;
import com.interviewer.question.dto.ProblemDetailResponse;
import com.interviewer.question.entity.ProblemEntity;
import com.interviewer.question.repository.ProblemRepository;
import com.interviewer.question.service.CatalogService;
import com.interviewer.room.service.LiveKitTokenService;
import com.interviewer.room.service.WaitingRoomService;
import com.interviewer.user.entity.UserEntity;
import com.interviewer.user.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates interview sessions, activates Redis room slots, and mints LiveKit JWT tokens.
 */
@Service
public class InterviewSessionService {

    private static final Set<String> PROBLEM_ROUNDS = Set.of("dsa", "sql", "system_design", "frontend");

    private final InterviewSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final ProblemRepository problemRepository;
    private final CatalogService catalogService;
    private final WaitingRoomService waitingRoomService;
    private final LiveKitTokenService liveKitTokenService;

    public InterviewSessionService(
            InterviewSessionRepository sessionRepository,
            UserRepository userRepository,
            ProblemRepository problemRepository,
            CatalogService catalogService,
            WaitingRoomService waitingRoomService,
            LiveKitTokenService liveKitTokenService) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.problemRepository = problemRepository;
        this.catalogService = catalogService;
        this.waitingRoomService = waitingRoomService;
        this.liveKitTokenService = liveKitTokenService;
    }

    @Transactional
    public StartSessionResponse startSession(UUID userId, StartSessionRequest req) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean hasUnlimited = user.getUnlimitedUntil() != null
                && user.getUnlimitedUntil().isAfter(Instant.now());
        if (!hasUnlimited && user.getCredits() <= 0) {
            throw new BadRequestException(
                    ErrorCode.INSUFFICIENT_CREDITS,
                    "No interview credits remaining. Please upgrade your plan.");
        }

        String roundType = req.roundType().trim().toLowerCase(Locale.ROOT);
        ProblemDetailResponse problemDetail = resolveProblem(roundType, req.difficulty(), req.problemSlug());

        InterviewSessionEntity session = new InterviewSessionEntity();
        session.setUserId(userId);
        session.setRoundType(roundType);
        session.setInterviewerKey(req.interviewerKey().trim().toLowerCase(Locale.ROOT));
        session.setDifficulty(req.difficulty());
        session.setLanguage(req.language());
        session.setCompanyTag(req.companyTag());
        session.setTopicTag(req.topicTag());
        session.setJdText(req.jdText());
        session.setProblemId(problemDetail != null ? problemDetail.id() : null);
        session.setStatus("created");

        InterviewSessionEntity saved = sessionRepository.save(session);
        String roomName = "iv-" + saved.getId();
        saved.setLivekitRoom(roomName);
        sessionRepository.save(saved);

        waitingRoomService.markRoomActive(userId);

        String displayName = user.getPreferredName() != null && !user.getPreferredName().isBlank()
                ? user.getPreferredName()
                : user.getUsername();
        String token = liveKitTokenService.createParticipantToken(userId, displayName, roomName);

        return new StartSessionResponse(
                saved.getId(),
                roomName,
                liveKitTokenService.getLiveKitUrl(),
                token,
                saved.getRoundType(),
                saved.getInterviewerKey(),
                saved.getDifficulty(),
                saved.getLanguage(),
                problemDetail);
    }

    @Transactional
    public void endSession(UUID userId, UUID sessionId, String endReason) {
        InterviewSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Session not found"));

        if (!session.getUserId().equals(userId)) {
            throw new BadRequestException(ErrorCode.FORBIDDEN, "You do not own this session");
        }

        session.setStatus("completed");
        session.setEndReason(endReason != null && !endReason.isBlank() ? endReason : "user_ended");
        session.setEndedAt(Instant.now());
        sessionRepository.save(session);

        waitingRoomService.leave(userId);
    }

    private ProblemDetailResponse resolveProblem(String roundType, String difficulty, String problemSlug) {
        if (!PROBLEM_ROUNDS.contains(roundType)) {
            return null;
        }
        if (problemSlug != null && !problemSlug.isBlank()) {
            return catalogService.getProblemBySlug(problemSlug.trim());
        }
        List<ProblemEntity> candidates = (difficulty != null && !difficulty.isBlank())
                ? problemRepository.findByRoundTypeAndDifficulty(roundType, difficulty.trim())
                : List.of();
        if (!candidates.isEmpty()) {
            return catalogService.getProblemBySlug(candidates.get(0).getSlug());
        }
        return problemRepository.findAll().stream()
                .filter(p -> p.getRoundType().equalsIgnoreCase(roundType))
                .findFirst()
                .map(p -> catalogService.getProblemBySlug(p.getSlug()))
                .orElse(null);
    }
}
