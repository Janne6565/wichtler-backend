package com.janne6565.wichtler.services.core;

import com.janne6565.wichtler.entity.MemberEntity;
import com.janne6565.wichtler.model.action.UpdateWishAction;
import com.janne6565.wichtler.model.core.AssignmentDto;
import com.janne6565.wichtler.model.core.MemberNameDto;
import com.janne6565.wichtler.model.core.MemberSessionViewDto;
import com.janne6565.wichtler.model.core.SessionStatus;
import com.janne6565.wichtler.model.exception.PasswordChangeRequiredException;
import com.janne6565.wichtler.model.exception.SessionNotFoundException;
import com.janne6565.wichtler.model.exception.SessionNotRolledException;
import com.janne6565.wichtler.repository.AssignmentRepository;
import com.janne6565.wichtler.repository.MemberRepository;
import com.janne6565.wichtler.security.WichtlerPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The participant's side of a round. Works for member tokens and for an organiser who takes part:
 * their seat is found through the admin link instead of the token subject.
 */
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final AssignmentRepository assignmentRepository;
    private final DtoMapper mapper;

    @Transactional(readOnly = true)
    public MemberSessionViewDto view(WichtlerPrincipal principal, UUID sessionId) {
        MemberEntity me = resolve(principal, sessionId);
        List<MemberNameDto> members = memberRepository.findBySessionIdOrderByJoinedAtAsc(sessionId).stream()
                .map(member -> new MemberNameDto(member.getId(), member.getDisplayName(), member.getId().equals(me.getId())))
                .toList();
        AssignmentDto assignment = me.getSession().getStatus() == SessionStatus.ROLLED
                ? assignmentRepository.findByGiverId(me.getId())
                        .map(a -> new AssignmentDto(a.getReceiver().getDisplayName(), a.getReceiver().getWish(), a.getReceiver().getWishUpdatedAt()))
                        .orElse(null)
                : null;
        return new MemberSessionViewDto(mapper.sessionInfo(me.getSession()), mapper.self(me), members, assignment);
    }

    @Transactional
    public void updateWish(WichtlerPrincipal principal, UUID sessionId, UpdateWishAction action) {
        MemberEntity me = resolve(principal, sessionId);
        me.setWish(Names.optional(action.wish()));
        me.setWishUpdatedAt(Instant.now());
    }

    /** Records that the member opened their envelope; the organiser sees only the count. */
    @Transactional
    public void openEnvelope(WichtlerPrincipal principal, UUID sessionId) {
        MemberEntity me = resolve(principal, sessionId);
        if (me.getSession().getStatus() != SessionStatus.ROLLED) {
            throw new SessionNotRolledException();
        }
        if (me.getEnvelopeOpenedAt() == null) {
            me.setEnvelopeOpenedAt(Instant.now());
        }
    }

    private MemberEntity resolve(WichtlerPrincipal principal, UUID sessionId) {
        MemberEntity member;
        if (principal.isAdmin()) {
            member = memberRepository.findBySessionIdAndAdminId(sessionId, principal.id())
                    .orElseThrow(SessionNotFoundException::new);
        } else {
            if (!sessionId.equals(principal.sessionId())) {
                throw new SessionNotFoundException();
            }
            member = memberRepository.findById(principal.id()).orElseThrow(SessionNotFoundException::new);
            if (member.isMustChangePassword()) {
                throw new PasswordChangeRequiredException();
            }
        }
        return member;
    }
}
