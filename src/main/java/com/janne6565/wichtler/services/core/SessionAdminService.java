package com.janne6565.wichtler.services.core;

import com.janne6565.wichtler.entity.AdminUserEntity;
import com.janne6565.wichtler.entity.AssignmentEntity;
import com.janne6565.wichtler.entity.ExclusionEntity;
import com.janne6565.wichtler.entity.MemberEntity;
import com.janne6565.wichtler.entity.WichtelSessionEntity;
import com.janne6565.wichtler.model.action.CreateExclusionAction;
import com.janne6565.wichtler.model.action.SessionAction;
import com.janne6565.wichtler.model.admin.AdminSessionDetailDto;
import com.janne6565.wichtler.model.admin.AdminSessionSummaryDto;
import com.janne6565.wichtler.model.admin.OneTimePasswordDto;
import com.janne6565.wichtler.model.admin.RevealedAssignmentDto;
import com.janne6565.wichtler.model.admin.RollCheckDto;
import com.janne6565.wichtler.model.core.SessionStatus;
import com.janne6565.wichtler.model.exception.ExclusionExistsException;
import com.janne6565.wichtler.model.exception.ExclusionInvalidException;
import com.janne6565.wichtler.model.exception.ExclusionNotFoundException;
import com.janne6565.wichtler.model.exception.MemberNotFoundException;
import com.janne6565.wichtler.model.exception.NameTakenException;
import com.janne6565.wichtler.model.exception.NotRevealedException;
import com.janne6565.wichtler.model.exception.OrganiserSeatException;
import com.janne6565.wichtler.model.exception.RollImpossibleException;
import com.janne6565.wichtler.model.exception.SessionNotFoundException;
import com.janne6565.wichtler.model.exception.SessionNotOpenException;
import com.janne6565.wichtler.model.exception.SessionNotRolledException;
import com.janne6565.wichtler.repository.AdminUserRepository;
import com.janne6565.wichtler.repository.AssignmentRepository;
import com.janne6565.wichtler.repository.ExclusionRepository;
import com.janne6565.wichtler.repository.MemberRepository;
import com.janne6565.wichtler.repository.WichtelSessionRepository;
import com.janne6565.wichtler.security.WichtlerPrincipal;
import com.janne6565.wichtler.services.draw.AssignmentDrawer;
import com.janne6565.wichtler.services.draw.AssignmentDrawer.Pair;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everything an organiser does with their rounds. Every method checks ownership first. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SessionAdminService {

    private final WichtelSessionRepository sessionRepository;
    private final MemberRepository memberRepository;
    private final ExclusionRepository exclusionRepository;
    private final AssignmentRepository assignmentRepository;
    private final AdminUserRepository adminUserRepository;
    private final WordCodeGenerator codeGenerator;
    private final PasswordEncoder passwordEncoder;
    private final DtoMapper mapper;
    private final AssignmentDrawer drawer = new AssignmentDrawer(new SecureRandom());

    @Transactional(readOnly = true)
    public List<AdminSessionSummaryDto> list(WichtlerPrincipal principal) {
        return sessionRepository.findByAdminIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(session -> {
                    List<MemberEntity> members = memberRepository.findBySessionIdOrderByJoinedAtAsc(session.getId());
                    String lastJoined = members.stream()
                            .filter(member -> !member.isOrganiser())
                            .max(Comparator.comparing(MemberEntity::getJoinedAt))
                            .map(MemberEntity::getDisplayName)
                            .orElse(null);
                    return new AdminSessionSummaryDto(session.getId(), session.getName(), session.getStatus(),
                            session.getInviteCode(), session.getBudget(), session.getGiftDate(), members.size(),
                            lastJoined, session.getRolledAt());
                })
                .toList();
    }

    @Transactional
    public AdminSessionDetailDto create(WichtlerPrincipal principal, SessionAction action) {
        AdminUserEntity admin = adminUserRepository.findById(principal.id()).orElseThrow(SessionNotFoundException::new);
        WichtelSessionEntity session = new WichtelSessionEntity(admin, codeGenerator.newInviteCode());
        apply(session, action);
        sessionRepository.save(session);
        if (session.isAdminParticipates()) {
            addOrganiserSeat(session, admin);
        }
        log.debug("Admin {} created session {}", admin.getId(), session.getId());
        return detail(session);
    }

    @Transactional(readOnly = true)
    public AdminSessionDetailDto get(WichtlerPrincipal principal, UUID sessionId) {
        return detail(owned(principal, sessionId, false));
    }

    /** Taking part can only be switched before the roll, since it changes who is in the draw. */
    @Transactional
    public AdminSessionDetailDto update(WichtlerPrincipal principal, UUID sessionId, SessionAction action) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        boolean participates = action.adminParticipates();
        if (participates != session.isAdminParticipates()) {
            requireOpen(session);
            if (participates) {
                addOrganiserSeat(session, session.getAdmin());
            } else {
                memberRepository.findBySessionIdAndAdminId(session.getId(), principal.id()).ifPresent(memberRepository::delete);
            }
        }
        apply(session, action);
        return detail(session);
    }

    @Transactional
    public AdminSessionDetailDto addExclusion(WichtlerPrincipal principal, UUID sessionId, CreateExclusionAction action) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        requireOpen(session);
        if (action.memberAId().equals(action.memberBId())) {
            throw new ExclusionInvalidException("A member cannot be excluded from themselves");
        }
        MemberEntity first = memberIn(session, action.memberAId());
        MemberEntity second = memberIn(session, action.memberBId());
        ExclusionEntity exclusion = new ExclusionEntity(session, first, second);
        if (exclusionRepository.existsByMemberAIdAndMemberBId(exclusion.getMemberA().getId(), exclusion.getMemberB().getId())) {
            throw new ExclusionExistsException();
        }
        exclusionRepository.save(exclusion);
        return detail(session);
    }

    @Transactional
    public AdminSessionDetailDto removeExclusion(WichtlerPrincipal principal, UUID sessionId, UUID exclusionId) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        requireOpen(session);
        ExclusionEntity exclusion = exclusionRepository.findById(exclusionId)
                .filter(e -> e.getSession().getId().equals(session.getId()))
                .orElseThrow(ExclusionNotFoundException::new);
        exclusionRepository.delete(exclusion);
        return detail(session);
    }

    @Transactional
    public AdminSessionDetailDto removeMember(WichtlerPrincipal principal, UUID sessionId, UUID memberId) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        requireOpen(session);
        MemberEntity member = memberIn(session, memberId);
        if (member.isOrganiser()) {
            throw new OrganiserSeatException();
        }
        exclusionRepository.findBySessionIdOrderByCreatedAtAsc(session.getId()).stream()
                .filter(e -> e.getMemberA().getId().equals(memberId) || e.getMemberB().getId().equals(memberId))
                .forEach(exclusionRepository::delete);
        memberRepository.delete(member);
        log.debug("Removed member {} from session {}", memberId, sessionId);
        return detail(session);
    }

    /** Replaces the password with a one-time one and signs the member out everywhere. */
    @Transactional
    public OneTimePasswordDto resetPassword(WichtlerPrincipal principal, UUID sessionId, UUID memberId) {
        WichtelSessionEntity session = owned(principal, sessionId, false);
        MemberEntity member = memberIn(session, memberId);
        if (member.isOrganiser()) {
            throw new OrganiserSeatException();
        }
        String oneTimePassword = codeGenerator.newOneTimePassword();
        member.setPasswordHash(passwordEncoder.encode(oneTimePassword));
        member.setMustChangePassword(true);
        member.bumpTokenVersion();
        log.debug("Reset password of member {}", memberId);
        return new OneTimePasswordDto(member.getDisplayName(), oneTimePassword);
    }

    @Transactional
    public AdminSessionDetailDto roll(WichtlerPrincipal principal, UUID sessionId) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        requireOpen(session);
        draw(session);
        return detail(session);
    }

    /** Draws again from scratch. Everyone gets a new person and opens a new envelope. */
    @Transactional
    public AdminSessionDetailDto reroll(WichtlerPrincipal principal, UUID sessionId) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        requireRolled(session);
        assignmentRepository.deleteBySessionId(session.getId());
        draw(session);
        return detail(session);
    }

    /** One-way: once revealed, members are told, and that cannot be taken back. */
    @Transactional
    public List<RevealedAssignmentDto> reveal(WichtlerPrincipal principal, UUID sessionId) {
        WichtelSessionEntity session = owned(principal, sessionId, true);
        requireRolled(session);
        if (session.getRevealedAt() == null) {
            session.setRevealedAt(Instant.now());
            log.info("Admin {} revealed the assignments of session {}", principal.id(), sessionId);
        }
        return revealedAssignments(session);
    }

    @Transactional(readOnly = true)
    public List<RevealedAssignmentDto> assignments(WichtlerPrincipal principal, UUID sessionId) {
        WichtelSessionEntity session = owned(principal, sessionId, false);
        if (session.getRevealedAt() == null) {
            throw new NotRevealedException();
        }
        return revealedAssignments(session);
    }

    private void draw(WichtelSessionEntity session) {
        List<MemberEntity> members = memberRepository.findBySessionIdOrderByJoinedAtAsc(session.getId());
        Map<UUID, MemberEntity> byId = members.stream().collect(Collectors.toMap(MemberEntity::getId, Function.identity()));
        Set<Pair<UUID>> exclusions = exclusionPairs(session);
        List<UUID> ids = members.stream().map(MemberEntity::getId).toList();
        AssignmentDrawer.Feasibility<UUID> feasibility = drawer.check(ids, exclusions);
        if (!feasibility.possible()) {
            throw new RollImpossibleException(feasibility.blocker(), nameOf(byId, feasibility.blockedMember()));
        }
        drawer.draw(ids, exclusions).forEach((giver, receiver) ->
                assignmentRepository.save(new AssignmentEntity(session, byId.get(giver), byId.get(receiver))));
        members.forEach(member -> member.setEnvelopeOpenedAt(null));
        session.setStatus(SessionStatus.ROLLED);
        session.setRolledAt(Instant.now());
        log.info("Rolled session {} with {} members", session.getId(), members.size());
    }

    private AdminSessionDetailDto detail(WichtelSessionEntity session) {
        List<MemberEntity> members = memberRepository.findBySessionIdOrderByJoinedAtAsc(session.getId());
        List<ExclusionEntity> exclusions = exclusionRepository.findBySessionIdOrderByCreatedAtAsc(session.getId());
        Map<UUID, MemberEntity> byId = members.stream().collect(Collectors.toMap(MemberEntity::getId, Function.identity()));
        AssignmentDrawer.Feasibility<UUID> feasibility = drawer.check(
                members.stream().map(MemberEntity::getId).toList(), exclusionPairs(session));
        int opened = (int) members.stream().filter(member -> member.getEnvelopeOpenedAt() != null).count();
        return new AdminSessionDetailDto(
                mapper.sessionInfo(session),
                session.getInviteCode(),
                session.isAdminParticipates(),
                members.stream().map(mapper::adminMember).toList(),
                exclusions.stream().map(mapper::exclusion).toList(),
                new RollCheckDto(feasibility.possible(), feasibility.blocker(), nameOf(byId, feasibility.blockedMember())),
                opened);
    }

    /** Ordered along the circle(s), so the list reads "A gives B, B gives C, ...". */
    private List<RevealedAssignmentDto> revealedAssignments(WichtelSessionEntity session) {
        Map<UUID, AssignmentEntity> byGiver = new HashMap<>();
        assignmentRepository.findBySessionId(session.getId()).forEach(a -> byGiver.put(a.getGiver().getId(), a));
        List<RevealedAssignmentDto> ordered = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (MemberEntity start : memberRepository.findBySessionIdOrderByJoinedAtAsc(session.getId())) {
            UUID current = start.getId();
            while (byGiver.containsKey(current) && seen.add(current)) {
                AssignmentEntity a = byGiver.get(current);
                ordered.add(new RevealedAssignmentDto(a.getGiver().getId(), a.getGiver().getDisplayName(),
                        a.getReceiver().getId(), a.getReceiver().getDisplayName()));
                current = a.getReceiver().getId();
            }
        }
        return ordered;
    }

    private Set<Pair<UUID>> exclusionPairs(WichtelSessionEntity session) {
        return exclusionRepository.findBySessionIdOrderByCreatedAtAsc(session.getId()).stream()
                .map(e -> Pair.of(e.getMemberA().getId(), e.getMemberB().getId()))
                .collect(Collectors.toSet());
    }

    private void addOrganiserSeat(WichtelSessionEntity session, AdminUserEntity admin) {
        String key = Names.key(admin.getDisplayName());
        if (memberRepository.existsBySessionIdAndNameKey(session.getId(), key)) {
            throw new NameTakenException();
        }
        MemberEntity seat = new MemberEntity(session, Names.clean(admin.getDisplayName()), key);
        seat.setAdmin(admin);
        memberRepository.save(seat);
    }

    private static void apply(WichtelSessionEntity session, SessionAction action) {
        session.setName(Names.clean(action.name()));
        session.setBudget(action.budget());
        session.setGiftDate(action.giftDate());
        session.setGiftTime(action.giftTime());
        session.setLocation(Names.optional(action.location()));
        session.setNote(Names.optional(action.note()));
        session.setAdminParticipates(action.adminParticipates());
    }

    private WichtelSessionEntity owned(WichtlerPrincipal principal, UUID sessionId, boolean lock) {
        return (lock ? sessionRepository.findAndLockById(sessionId) : sessionRepository.findById(sessionId))
                .filter(session -> session.getAdmin().getId().equals(principal.id()))
                .orElseThrow(SessionNotFoundException::new);
    }

    private MemberEntity memberIn(WichtelSessionEntity session, UUID memberId) {
        return memberRepository.findById(memberId)
                .filter(member -> member.getSession().getId().equals(session.getId()))
                .orElseThrow(MemberNotFoundException::new);
    }

    private static void requireOpen(WichtelSessionEntity session) {
        if (session.getStatus() != SessionStatus.OPEN) {
            throw new SessionNotOpenException();
        }
    }

    private static void requireRolled(WichtelSessionEntity session) {
        if (session.getStatus() != SessionStatus.ROLLED) {
            throw new SessionNotRolledException();
        }
    }

    private static String nameOf(Map<UUID, MemberEntity> byId, UUID id) {
        return id == null || !byId.containsKey(id) ? null : byId.get(id).getDisplayName();
    }
}
